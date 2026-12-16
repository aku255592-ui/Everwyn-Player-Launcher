import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.*;
import java.time.Instant;
import java.util.*;
import java.util.zip.ZipFile;

final class PlayerPack {
    static final String MC="1.21.1", LOADER="neoforge";
    static final long FILE_LIMIT=256L*1024*1024,PLAN_LIMIT=1024L*1024*1024;
    record Item(String project,String version,String title,String filename,String url,String sha512,long size,List<Object> deps) {}
    record Stage(String id,String title,String pinnedVersion,String description) {
        public String toString(){return title;}
    }
    static final List<Stage> STAGES=List.of(
        new Stage("dragons-dev","Драконы · DEV","j1PQ6mlI","Book of Dragons 1.4.2 + обязательные зависимости из Modrinth"),
        new Stage("horses-dev","Лошади · DEV","","SWEM 1.6.14, библиотеки по файлу автора, ручная загрузка CurseForge"),
        new Stage("cooking-dev","Кулинария · DEV","opCbq7uB","Farmer’s Delight 1.2.9 + обязательные зависимости из Modrinth")
    );
    final Path root; int calls;
    PlayerPack(Path root){this.root=root.toAbsolutePath().normalize();}
    static String id(String s)throws IOException{if(!s.matches("[A-Za-z0-9_-]{1,80}"))throw new IOException("Неверный ID.");return s;}
    static String safeFilename(String s)throws IOException{
        if(s.length()>180||s.contains("..")||!s.matches("[A-Za-z0-9][A-Za-z0-9._+() -]*\\.jar")||s.matches("(?i)^(CON|PRN|AUX|NUL|COM[1-9]|LPT[1-9])(\\..*)?$"))throw new IOException("Недопустимое имя JAR: "+s);return s;
    }
    static void noLinks(Path p)throws IOException{
        for(Path a=p.toAbsolutePath().normalize();a!=null;a=a.getParent())if(Files.isSymbolicLink(a)||(Files.exists(a,LinkOption.NOFOLLOW_LINKS)&&!a.toRealPath().equals(a.toAbsolutePath().normalize())))throw new IOException("Ссылка или перенаправление: "+a);
    }
    Path prepare(Stage stage)throws IOException{
        if(!STAGES.contains(stage))throw new IOException("Неизвестный профиль.");
        Path dir=root.resolve("Instances").resolve(stage.id).normalize();if(!dir.startsWith(root))throw new IOException("Неверный путь.");
        noLinks(dir);
        Path marker=dir.resolve(".everwyn-player-dev");
        if(Files.exists(dir,LinkOption.NOFOLLOW_LINKS)){
            if(!Files.isDirectory(dir)||!Files.isRegularFile(marker,LinkOption.NOFOLLOW_LINKS)||!Files.readString(marker).equals("Everwyn player dev\n"+stage.id))throw new IOException("Папка существует без маркера Everwyn; файлы не изменены.");
        }else{Files.createDirectories(dir);Files.writeString(marker,"Everwyn player dev\n"+stage.id,StandardOpenOption.CREATE_NEW);}
        Path mods=dir.resolve("mods");noLinks(mods);Files.createDirectories(mods);return dir;
    }
    static boolean allowed(URI uri,boolean api){
        return "https".equals(uri.getScheme())&&uri.getUserInfo()==null&&(uri.getPort()==-1||uri.getPort()==443)&&Objects.equals(uri.getHost(),api?"api.modrinth.com":"cdn.modrinth.com");
    }
    static HttpURLConnection connect(URI u,boolean api)throws Exception{
        for(int i=0;i<5;i++){
            if(!allowed(u,api))throw new IOException("Источник не разрешён.");
            HttpURLConnection c=(HttpURLConnection)u.toURL().openConnection();c.setInstanceFollowRedirects(false);c.setConnectTimeout(15000);c.setReadTimeout(30000);c.setRequestProperty("User-Agent","Everwyn/Player-0.6 (private community modpack development)");
            int code=c.getResponseCode();
            if(code>=300&&code<400){String loc=c.getHeaderField("Location");c.disconnect();if(loc==null)throw new IOException("Нет адреса перенаправления.");u=u.resolve(loc);continue;}
            if(code!=200){c.disconnect();throw new IOException("Modrinth HTTP "+code+(code==429?" — лимит запросов, повтори позже.":""));}
            return c;
        }throw new IOException("Слишком много перенаправлений.");
    }
    Object json(String path)throws Exception{
        if(++calls>60)throw new IOException("Лимит запросов.");
        HttpURLConnection c=connect(URI.create("https://api.modrinth.com/v2"+path),true);
        try(InputStream in=c.getInputStream()){byte[] raw=in.readNBytes(8*1024*1024+1);if(raw.length>8*1024*1024)throw new IOException("Ответ слишком большой.");return new MiniJson.Json(new String(raw,StandardCharsets.UTF_8)).parse();}finally{c.disconnect();}
    }
    @SuppressWarnings("unchecked") static Map<String,Object> obj(Object o){return o instanceof Map?(Map<String,Object>)o:Map.of();}
    @SuppressWarnings("unchecked") static List<Object> arr(Object o){return o instanceof List?(List<Object>)o:List.of();}
    static String str(Map<String,Object> m,String k){Object v=m.get(k);return v==null?"":String.valueOf(v);}
    static long num(Object o){return o instanceof Number n?n.longValue():0;}
    static String enc(String s){return URLEncoder.encode(s,StandardCharsets.UTF_8);}
    static Instant date(String s){try{return Instant.parse(s);}catch(Exception e){return Instant.EPOCH;}}
    Item parseVersion(Map<String,Object> v, String expectedProject)throws Exception{
        String project=id(str(v,"project_id")),vid=id(str(v,"id"));
        if(!expectedProject.isBlank()&&!expectedProject.equals(project))throw new IOException("ID проекта не совпадает.");
        if(!"release".equals(str(v,"version_type"))||!arr(v.get("game_versions")).contains(MC)||!arr(v.get("loaders")).contains(LOADER))throw new IOException("Нет стабильного релиза с нужными тегами: "+vid);
        Map<String,Object> selected=null;for(Object o:arr(v.get("files"))){Map<String,Object> f=obj(o);if(Boolean.TRUE.equals(f.get("primary"))){selected=f;break;}if(selected==null)selected=f;}
        if(selected==null)throw new IOException("Релиз без файлов.");
        String filename=safeFilename(str(selected,"filename")),url=str(selected,"url"),hash=str(obj(selected.get("hashes")),"sha512");long size=num(selected.get("size"));
        if(!hash.matches("[a-fA-F0-9]{128}")||size<=0||size>FILE_LIMIT||!allowed(URI.create(url),false))throw new IOException("Файл не прошёл проверку метаданных.");
        return new Item(project,vid,str(v,"version_number"),filename,url,hash,size,arr(v.get("dependencies")));
    }
    Item byVersion(String version,String project)throws Exception{return parseVersion(obj(json("/version/"+id(version))),project);}
    Item latest(String project)throws Exception{
        List<Map<String,Object>> list=new ArrayList<>();for(Object o:arr(json("/project/"+id(project)+"/version?game_versions="+enc("[\""+MC+"\"]")+"&loaders="+enc("[\""+LOADER+"\"]"))))list.add(obj(o));
        list.sort(Comparator.comparing((Map<String,Object> m)->date(str(m,"date_published"))).reversed());
        for(Map<String,Object> m:list)if("release".equals(str(m,"version_type")))return parseVersion(m,project);
        throw new IOException("Нет стабильной версии зависимости: "+project);
    }
    List<Item> resolve(Stage stage)throws Exception{
        if(stage.pinnedVersion.isBlank())throw new IOException("Эта сборка пока требует ручного скачивания.");
        calls=0;Map<String,Item> found=new LinkedHashMap<>();Set<String> incompatible=new HashSet<>();
        resolveOne(byVersion(stage.pinnedVersion,stage.id.equals("dragons-dev")?"fJee0CPJ":""),found,incompatible,0);
        if(stage.id.equals("dragons-dev"))resolveOne(byVersion("jSD5oqK8","94WRYNtT"),found,incompatible,0);
        long total=0;Set<String> names=new HashSet<>();
        for(Item i:found.values()){total+=i.size;if(!names.add(i.filename.toLowerCase(Locale.ROOT)))throw new IOException("Два файла с одним именем.");if(incompatible.contains(i.project))throw new IOException("Обнаружена несовместимая зависимость: "+i.project);}
        if(total>PLAN_LIMIT)throw new IOException("Слишком большая сборка.");
        return List.copyOf(found.values());
    }
    void resolveOne(Item item,Map<String,Item> found,Set<String> incompatible,int depth)throws Exception{
        if(depth>12||found.size()>30)throw new IOException("Слишком большое дерево.");
        Item old=found.get(item.project);if(old!=null){if(!old.version.equals(item.version))throw new IOException("Конфликт версий: "+item.project);return;}
        found.put(item.project,item);
        for(Object o:item.deps){Map<String,Object> d=obj(o);String kind=str(d,"dependency_type"),project=str(d,"project_id"),version=str(d,"version_id");
            if(kind.equals("incompatible")){if(!project.isBlank())incompatible.add(project);else throw new IOException("Неизвестный конфликт версии.");continue;}
            if(!kind.equals("required"))continue;
            if(!version.isBlank())resolveOne(byVersion(version,project),found,incompatible,depth+1);
            else if(!project.isBlank()){if(!found.containsKey(project))resolveOne(latest(project),found,incompatible,depth+1);}
            else throw new IOException("Обязательный файл без ID. Нужна ручная проверка.");
        }
    }
    static String digest(Path p,String algorithm)throws Exception{MessageDigest d=MessageDigest.getInstance(algorithm);try(InputStream in=Files.newInputStream(p)){byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1)d.update(b,0,n);}return HexFormat.of().formatHex(d.digest());}
    static void ensureNeoForgeJar(Path p)throws IOException{try(ZipFile z=new ZipFile(p.toFile())){if(z.getEntry("META-INF/neoforge.mods.toml")==null&&z.getEntry("META-INF/mods.toml")==null)throw new IOException("Не найден манифест Forge/NeoForge в JAR. Это не проверка совместимости.");}}
    Path target(Path dir,String filename)throws Exception{
        Path mods=dir.resolve("mods");Path t=mods.resolve(safeFilename(filename));noLinks(t);if(!t.normalize().startsWith(mods))throw new IOException("Путь вне mods.");return t;
    }
    String install(Stage stage,List<Item> plan)throws Exception{
        Path dir=prepare(stage);Path mods=dir.resolve("mods");if(plan.isEmpty())throw new IOException("Пустой план.");
        Set<String> approved=new HashSet<>();for(Item i:plan)approved.add(i.filename);
        try(var stream=Files.list(mods)){for(Path p:stream.toList())if(p.toString().toLowerCase(Locale.ROOT).endsWith(".jar")&&!approved.contains(p.getFileName().toString()))throw new IOException("В папке уже есть другой JAR: "+p.getFileName()+". Неизвестные моды не заменены.");}
        StringBuilder report=new StringBuilder();StringBuilder manifest=new StringBuilder("project\tversion\tfilename\tsha512\tsha256\n");
        for(Item item:plan){
            Path dst=target(dir,item.filename);
            if(Files.exists(dst,LinkOption.NOFOLLOW_LINKS)){
                if(!Files.isRegularFile(dst,LinkOption.NOFOLLOW_LINKS)||Files.size(dst)!=item.size||!digest(dst,"SHA-512").equalsIgnoreCase(item.sha512))throw new IOException("Файл уже есть, но отличается: "+item.filename);
                ensureNeoForgeJar(dst);report.append("Уже проверен: ").append(item.filename).append("\n");
            }else{
                Path tmp=Files.createTempFile(mods,"download-",".part");
                try{
                    long total=0;HttpURLConnection c=connect(URI.create(item.url),false);
                    try(InputStream in=c.getInputStream();OutputStream out=Files.newOutputStream(tmp)){byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1){total+=n;if(total>item.size||total>FILE_LIMIT)throw new IOException("Превышен размер файла.");out.write(b,0,n);}}finally{c.disconnect();}
                    if(total!=item.size||!digest(tmp,"SHA-512").equalsIgnoreCase(item.sha512))throw new IOException("Ошибка контрольной суммы: "+item.filename);
                    ensureNeoForgeJar(tmp);Files.move(tmp,dst);report.append("Скачан и проверен: ").append(item.filename).append("\n");
                }finally{Files.deleteIfExists(tmp);}
            }
            manifest.append(item.project).append('\t').append(item.version).append('\t').append(item.filename).append('\t').append(item.sha512).append('\t').append(digest(dst,"SHA-256")).append('\n');
        }
        Path lock=Files.createTempFile(dir,"pack-lock-",".tsv");Files.writeString(lock,manifest.toString());
        return report+"\nОтчёт: "+lock+"\nПроверены файлы, не совместимость игры. Запусти профиль вручную в официальном Minecraft Launcher.";
    }
    String importJar(Stage stage,Path src,String expectedHash)throws Exception{
        Path dir=prepare(stage);noLinks(src);if(!Files.isRegularFile(src,LinkOption.NOFOLLOW_LINKS)||Files.size(src)>FILE_LIMIT)throw new IOException("Неверный файл.");
        ensureNeoForgeJar(src);String hash=digest(src,"SHA-256");if(!hash.equalsIgnoreCase(expectedHash))throw new IOException("Файл изменился после подтверждения.");
        Path dest=target(dir,src.getFileName().toString());
        if(Files.exists(dest,LinkOption.NOFOLLOW_LINKS)){if(!hash.equalsIgnoreCase(digest(dest,"SHA-256")))throw new IOException("Существующий JAR отличается; не заменяем.");return "Файл уже есть: "+dest+"\nSHA-256: "+hash;}
        Path temp=Files.createTempFile(dest.getParent(),"import-",".part");try{Files.copy(src,temp,StandardCopyOption.REPLACE_EXISTING);if(!hash.equalsIgnoreCase(digest(temp,"SHA-256")))throw new IOException("Копия изменилась.");Files.move(temp,dest);}finally{Files.deleteIfExists(temp);}
        return "Импортирован: "+dest+"\nЛокальный SHA-256: "+hash+"\nИсточник и совместимость должны быть подтверждены вручную.";
    }
    String inventory(Stage stage)throws Exception{
        Path dir=prepare(stage);StringBuilder s=new StringBuilder("Путь игрового профиля:\n"+dir+"\n\n");
        try(var list=Files.list(dir.resolve("mods"))){for(Path p:list.sorted().toList())if(Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS)&&p.toString().endsWith(".jar"))s.append(p.getFileName()).append(" | ").append(Files.size(p)).append(" байт\n");}return s.toString();
    }
    static void selfTest()throws Exception{
        Path root=Files.createTempDirectory("everwyn-player-test-");PlayerPack p=new PlayerPack(root);Path dragons=p.prepare(STAGES.get(0)),horses=p.prepare(STAGES.get(1));if(dragons.equals(horses))throw new AssertionError("isolation");
        boolean blocked=false;try{safeFilename("../bad.jar");}catch(IOException e){blocked=true;}if(!blocked)throw new AssertionError("filename");
        if(allowed(URI.create("http://cdn.modrinth.com/test.jar"),false)||allowed(URI.create("https://bad.example/x.jar"),false)||!allowed(URI.create("https://cdn.modrinth.com/x.jar"),false))throw new AssertionError("hosts");
        Map<String,Object> f=Map.of("filename","test.jar","url","https://cdn.modrinth.com/x.jar","hashes",Map.of("sha512","a".repeat(128)),"size",100L,"primary",true);
        Map<String,Object> v=new HashMap<>();v.put("project_id","p123");v.put("id","v123");v.put("version_type","release");v.put("game_versions",List.of(MC));v.put("loaders",List.of(LOADER));v.put("version_number","1.0");v.put("files",List.of(f));
        if(!p.parseVersion(v,"p123").filename.equals("test.jar"))throw new AssertionError("version");
        v.put("loaders",List.of("fabric"));blocked=false;try{p.parseVersion(v,"p123");}catch(IOException e){blocked=true;}if(!blocked)throw new AssertionError("loader");
        Files.createDirectory(root.resolve("Instances").resolve("cooking-dev"));blocked=false;try{p.prepare(STAGES.get(2));}catch(IOException e){blocked=true;}if(!blocked)throw new AssertionError("marker");
        Path synthetic=root.resolve("fixture.jar");
        try(var out=new java.util.zip.ZipOutputStream(Files.newOutputStream(synthetic))){out.putNextEntry(new java.util.zip.ZipEntry("META-INF/neoforge.mods.toml"));out.write("modLoader='javafml'".getBytes(StandardCharsets.UTF_8));out.closeEntry();}
        String hash=digest(synthetic,"SHA-256");p.importJar(STAGES.get(1),synthetic,hash);
        if(!hash.equals(digest(horses.resolve("mods/fixture.jar"),"SHA-256"))||Files.exists(dragons.resolve("mods/fixture.jar")))throw new AssertionError("manual import isolation");
        if(!p.importJar(STAGES.get(1),synthetic,hash).contains("уже есть"))throw new AssertionError("cache");
        blocked=false;try{p.importJar(STAGES.get(1),synthetic,"0".repeat(64));}catch(IOException e){blocked=true;}if(!blocked)throw new AssertionError("bad hash");
        System.out.println("PASS: isolated profiles, marker, safe filenames, HTTPS allowlist, version/loader metadata, local JAR hash and reuse");
    }
}
