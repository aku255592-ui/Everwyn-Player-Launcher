using System;
using System.Collections.Generic;
using System.Diagnostics;
using System.IO;
using System.IO.Compression;
using System.Linq;
using System.Net;
using System.Security.Cryptography;
using System.Text;
using System.Text.RegularExpressions;
using System.Web.Script.Serialization;
using Microsoft.Win32;

internal static class JavaBootstrap
{
    const string Api = "https://api.adoptium.net/v3/assets/latest/21/hotspot?architecture=x64&image_type=jre&os=windows&vendor=eclipse";
    const string Repo = "/adoptium/temurin21-binaries/releases/download/";
    const long Limit = 300L * 1024 * 1024;
    static readonly StringComparer Paths = StringComparer.OrdinalIgnoreCase;
    static string root, runtime;
    sealed class JavaInfo { public string Exe, Raw; public Version Ver; }

    static int Main(string[] args)
    {
        Console.OutputEncoding = Encoding.UTF8;
        root = Path.GetFullPath(AppDomain.CurrentDomain.BaseDirectory);
        runtime = Path.Combine(root, "runtime");
        try {
            if (args.Length == 1 && args[0] == "--self-test") { SelfTest(); return 0; }
            if (!Environment.Is64BitOperatingSystem || String.Equals(Environment.GetEnvironmentVariable("PROCESSOR_ARCHITEW6432") ?? Environment.GetEnvironmentVariable("PROCESSOR_ARCHITECTURE"),"ARM64",StringComparison.OrdinalIgnoreCase))
                throw new Exception("This Everwyn test build supports Windows x64 (Intel/AMD) only.");
            if (!File.Exists(Path.Combine(root,"Everwyn-Player.jar")))
                throw new Exception("Everwyn-Player.jar is missing. Extract the whole ZIP.");
            Console.WriteLine("=== EVERWYN | Java Player Runtime 0.6 ===");
            Console.WriteLine("Required: Java 21, 64-bit. Checking Java installations...");
            JavaInfo java = FindJava();
            bool update = args.Length == 1 && args[0] == "--update";
            if (java != null) Console.WriteLine("Found Java " + java.Raw + " at " + java.Exe);
            if (java == null || update) {
                Console.WriteLine(java == null ? "Compatible Java not found." : "Check/install latest Java 21 for Everwyn?");
                Console.WriteLine("Download official Eclipse Temurin 21 x64 JRE into Everwyn/runtime? [Y/N]");
                if (String.Equals(Console.ReadLine(), "Y", StringComparison.OrdinalIgnoreCase)) {
                    try {
                        JavaInfo installed = DownloadLatest();
                        if (java == null || installed.Ver.CompareTo(java.Ver)>=0) java=installed;
                    } catch(Exception e) {
                        Console.WriteLine("Download/update failed: " + e.Message);
                        if (java == null) throw;
                        Console.WriteLine("Continuing with the previously found Java.");
                    }
                }
            }
            if (java == null) {
                Console.WriteLine("No usable Java. Install official 64-bit Java 21 or provide its java.exe path.");
                Console.WriteLine("https://adoptium.net/temurin/releases/?version=21");
                Console.Write("Full path to java.exe (or Enter to exit): ");
                string manual=Console.ReadLine();
                if(!String.IsNullOrWhiteSpace(manual)) java=Probe(manual.Trim().Trim('"'));
            }
            if(java==null) return 2;
            if(update) { Console.WriteLine("Ready: Java " + java.Raw); return 0; }
            Console.WriteLine("Starting Everwyn: Java " + java.Raw);
            ProcessStartInfo p=new ProcessStartInfo(java.Exe, "-jar \"" + Path.Combine(root,"Everwyn-Player.jar") + "\"");
            p.WorkingDirectory=root; p.UseShellExecute=false;
            p.EnvironmentVariables.Remove("JAVA_TOOL_OPTIONS");p.EnvironmentVariables.Remove("_JAVA_OPTIONS");p.EnvironmentVariables.Remove("JDK_JAVA_OPTIONS");
            using(Process child=Process.Start(p)) { child.WaitForExit(); return child.ExitCode; }
        } catch(Exception e) { Console.WriteLine("Everwyn: "+e.Message); return 1; }
    }

    static JavaInfo Parse(string output, string exe)
    {
        Match version=Regex.Match(output,@"(?m)^\s*java\.version\s*=\s*(21(?:\.\d+){0,3}(?:\+\d+)?)\s*$");
        Match arch=Regex.Match(output,@"(?m)^\s*sun\.arch\.data\.model\s*=\s*64\s*$");
        Match osarch=Regex.Match(output,@"(?m)^\s*os\.arch\s*=\s*(amd64|x86_64)\s*$",RegexOptions.IgnoreCase);
        if(!version.Success||!arch.Success||!osarch.Success) return null;
        string raw=version.Groups[1].Value;
        string[] vv=raw.Split('+');
        string[] fields=vv[0].Split('.');
        int a=0,b=0,c=0; if(fields.Length>1&&!Int32.TryParse(fields[1],out a))return null;
        if(fields.Length>2&&!Int32.TryParse(fields[2],out b))return null;
        if(fields.Length>3&&!Int32.TryParse(fields[3],out c))return null;
        return new JavaInfo{Exe=exe,Raw=raw,Ver=new Version(21,a,b,c)};
    }
    static JavaInfo Probe(string file)
    {
        try {
            if(!Path.IsPathRooted(file))return null;
            string exe=Path.GetFullPath(file);
            if(!Paths.Equals(Path.GetFileName(exe),"java.exe")||!File.Exists(exe))return null;
            var p=new ProcessStartInfo(exe,"-XshowSettings:properties -version");
            p.UseShellExecute=false;p.CreateNoWindow=true;p.RedirectStandardError=true;
            p.WorkingDirectory=Path.GetDirectoryName(exe);
            p.EnvironmentVariables.Remove("JAVA_TOOL_OPTIONS");p.EnvironmentVariables.Remove("_JAVA_OPTIONS");p.EnvironmentVariables.Remove("JDK_JAVA_OPTIONS");
            using(Process proc=Process.Start(p)){
                var result=proc.StandardError.ReadToEndAsync();
                if(!proc.WaitForExit(7000)){try{proc.Kill();}catch{}return null;}
                if(!result.Wait(2000)||proc.ExitCode!=0)return null;
                return Parse(result.Result,exe);
            }
        } catch {return null;}
    }
    static void Add(HashSet<string> set,string home) {
        try{if(!String.IsNullOrWhiteSpace(home)&&Path.IsPathRooted(home.Trim('"')))set.Add(Path.GetFullPath(Path.Combine(home.Trim('"'),"bin","java.exe")));}catch{}
    }
    static void Scan(HashSet<string> set,string dir,int depth) {
        if(depth<0||String.IsNullOrWhiteSpace(dir))return;
        try {
            if(!Directory.Exists(dir)||(File.GetAttributes(dir)&FileAttributes.ReparsePoint)!=0)return;
            Add(set,dir);
            if(depth>0)foreach(string sub in Directory.GetDirectories(dir).Take(100))Scan(set,sub,depth-1);
        }catch{}
    }
    static JavaInfo FindJava(){
        var set=new HashSet<string>(Paths);
        Add(set,Environment.GetEnvironmentVariable("JAVA_HOME"));
        try { if (Directory.Exists(runtime)) foreach (string d in Directory.GetDirectories(runtime,"temurin21-*")) { VerifyNoReparse(d); Scan(set,d,2); } } catch {}
        foreach(string dir in (Environment.GetEnvironmentVariable("PATH")??"").Split(';')){
            try{if(!String.IsNullOrWhiteSpace(dir)&&Path.IsPathRooted(dir.Trim('"')))set.Add(Path.Combine(dir.Trim('"'),"java.exe"));}catch{}
        }
        foreach(string pf in new[]{Environment.GetFolderPath(Environment.SpecialFolder.ProgramFiles),Environment.GetEnvironmentVariable("ProgramW6432"),Environment.GetEnvironmentVariable("ProgramFiles(x86)"),Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData)}){
            if(String.IsNullOrWhiteSpace(pf))continue;
            foreach(string vendor in new[]{"Java","Eclipse Adoptium","Microsoft","Amazon Corretto","Zulu","BellSoft","Semeru","Programs\\Eclipse Adoptium","Minecraft Launcher\\runtime","Packages\\Microsoft.4297127D64EC6_8wekyb3d8bbwe\\LocalCache\\Local\\runtime"}) Scan(set,Path.Combine(pf,vendor),3);
        }
        Scan(set,Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.ApplicationData),".minecraft","runtime"),4);
        foreach(RegistryHive hive in new[]{RegistryHive.LocalMachine,RegistryHive.CurrentUser})
            foreach(RegistryView view in new[]{RegistryView.Registry64,RegistryView.Registry32})
                foreach(string key in new[]{@"SOFTWARE\JavaSoft\JDK",@"SOFTWARE\JavaSoft\Java Runtime Environment",@"SOFTWARE\JavaSoft\Java Development Kit",@"SOFTWARE\Eclipse Adoptium\JDK",@"SOFTWARE\Eclipse Adoptium\JRE"})
                    try{using(RegistryKey baseKey=RegistryKey.OpenBaseKey(hive,view))using(RegistryKey reg=baseKey.OpenSubKey(key)){if(reg==null)continue;foreach(string v in reg.GetSubKeyNames())using(RegistryKey sub=reg.OpenSubKey(v)){if(sub==null)continue;Add(set,sub.GetValue("JavaHome") as string);using(RegistryKey m=sub.OpenSubKey("hotspot\\MSI")){if(m!=null)Add(set,m.GetValue("Path") as string);}}}}catch{}
        JavaInfo best=null;
        foreach(string candidate in set){JavaInfo info=Probe(candidate);if(info!=null&&(best==null||info.Ver.CompareTo(best.Ver)>0))best=info;}
        return best;
    }
    static bool Allowed(Uri u) {
        if(u.Scheme!="https"||!u.IsDefaultPort||!String.IsNullOrEmpty(u.UserInfo))return false;
        return (u.Host=="api.adoptium.net"&&u.AbsolutePath.StartsWith("/v3/assets/latest/21/",StringComparison.Ordinal))
            ||(u.Host=="github.com"&&u.AbsolutePath.StartsWith(Repo,StringComparison.Ordinal))
            ||u.Host=="release-assets.githubusercontent.com"||u.Host=="objects.githubusercontent.com";
    }
    static HttpWebResponse Get(Uri u) {
        for(int i=0;i<6;i++) {
            if(!Allowed(u))throw new Exception("Untrusted download URL: "+u.Host);
            var req=(HttpWebRequest)WebRequest.Create(u);
            req.AllowAutoRedirect=false;req.Timeout=30000;req.ReadWriteTimeout=30000;
            req.UserAgent="EverwynPlayer/0.6";req.AutomaticDecompression=DecompressionMethods.GZip|DecompressionMethods.Deflate;
            var res=(HttpWebResponse)req.GetResponse();
            int code=(int)res.StatusCode;
            if(code>=300&&code<400){string loc=res.Headers["Location"];res.Dispose();if(String.IsNullOrEmpty(loc))throw new Exception("Missing redirect.");u=new Uri(u,loc);continue;}
            if(code==200)return res;
            res.Dispose();throw new Exception("HTTP "+code);
        }
        throw new Exception("Too many redirects.");
    }
    static byte[] ReadLimited(Stream stream,long max) {
        using(var m=new MemoryStream()){byte[] b=new byte[32768];int n;while((n=stream.Read(b,0,b.Length))>0){if(m.Length+n>max)throw new Exception("Response exceeds limit.");m.Write(b,0,n);}return m.ToArray();}
    }
    static string Hex(byte[] b){return BitConverter.ToString(b).Replace("-","").ToLowerInvariant();}
    static string SafeEntry(string baseDir,string entry) {
        string p=Path.GetFullPath(Path.Combine(baseDir,entry.Replace('/',Path.DirectorySeparatorChar)));
        string prefix=Path.GetFullPath(baseDir).TrimEnd(Path.DirectorySeparatorChar)+Path.DirectorySeparatorChar;
        if(!p.StartsWith(prefix,StringComparison.OrdinalIgnoreCase)||entry.Contains(":"))throw new Exception("Unsafe ZIP entry: "+entry);
        return p;
    }
    static void VerifyNoReparse(string dir) {
        for(DirectoryInfo d=new DirectoryInfo(dir);d!=null;d=d.Parent)
            if(d.Exists&&(d.Attributes&FileAttributes.ReparsePoint)!=0)throw new Exception("Runtime path is a link/junction: "+d.FullName);
    }
    static JavaInfo DownloadLatest() {
        ServicePointManager.SecurityProtocol=(SecurityProtocolType)3072;
        VerifyNoReparse(runtime);Directory.CreateDirectory(runtime);
        string json;
        using(var r=Get(new Uri(Api)))using(var stream=r.GetResponseStream())json=Encoding.UTF8.GetString(ReadLimited(stream,2*1024*1024));
        var ser=new JavaScriptSerializer();var list=ser.DeserializeObject(json) as object[];
        if(list==null||list.Length==0)throw new Exception("No Temurin release.");
        var rec=(Dictionary<string,object>)list[0];var binary=(Dictionary<string,object>)rec["binary"];
        if((string)binary["architecture"]!="x64"||(string)binary["os"]!="windows"||(string)binary["image_type"]!="jre")throw new Exception("Mismatched runtime.");
        var pkg=(Dictionary<string,object>)binary["package"];string hash=(string)pkg["checksum"];
        var url=new Uri((string)pkg["link"]);long size=Convert.ToInt64(pkg["size"]);
        if(!Regex.IsMatch(hash,"^[0-9a-fA-F]{64}$")||size<=0||size>Limit||!Allowed(url)||url.Host!="github.com"||!url.AbsolutePath.EndsWith(".zip",StringComparison.OrdinalIgnoreCase))throw new Exception("Unsafe release metadata.");
        string dest=Path.Combine(runtime,"temurin21-"+hash.ToLowerInvariant());
        VerifyNoReparse(dest);
        if(Directory.Exists(dest)){var existing=new HashSet<string>(Paths);Scan(existing,dest,2);foreach(string e in existing){JavaInfo found=Probe(e);if(found!=null){Console.WriteLine("This runtime is already installed.");return found;}}throw new Exception("Runtime directory already exists but is unusable: "+dest);}
        string work=Path.Combine(runtime,"download-"+Guid.NewGuid().ToString("N"));Directory.CreateDirectory(work);
        string zip=Path.Combine(work,"runtime.zip"),extracted=Path.Combine(work,"files");Directory.CreateDirectory(extracted);
        try {
            Console.WriteLine("Downloading " + (size/1048576) + " MB from Eclipse Adoptium...");
            long total=0;int last=-1;
            using(var response=Get(url))using(var input=response.GetResponseStream())using(var file=new FileStream(zip,FileMode.CreateNew,FileAccess.Write,FileShare.None)){
                byte[] b=new byte[65536];int n;while((n=input.Read(b,0,b.Length))>0){total+=n;if(total>size||total>Limit)throw new Exception("Download size mismatch.");file.Write(b,0,n);int step=(int)(total*10/size);if(step>last){Console.WriteLine((step*10)+"%");last=step;}}
            }
            if(total!=size)throw new Exception("Incomplete ZIP.");
            using(var alg=SHA256.Create())using(var file=File.OpenRead(zip))if(!String.Equals(Hex(alg.ComputeHash(file)),hash,StringComparison.OrdinalIgnoreCase))throw new Exception("SHA-256 mismatch; refusing to extract.");
            Console.WriteLine("SHA-256 OK. Extracting to private launcher folder...");
            long expanded=0;int entries=0;
            using(var z=ZipFile.OpenRead(zip))foreach(var entry in z.Entries){
                if(++entries>50000||entry.Length<0||entry.Length>1024L*1024*1024-expanded)throw new Exception("ZIP expansion limit.");
                expanded+=entry.Length;
                string target=SafeEntry(extracted,entry.FullName);
                if(String.IsNullOrEmpty(entry.Name)){Directory.CreateDirectory(target);continue;}
                Directory.CreateDirectory(Path.GetDirectoryName(target));
                using(var src=entry.Open())using(var dst=new FileStream(target,FileMode.CreateNew,FileAccess.Write,FileShare.None))src.CopyTo(dst);
            }
            var candidates=new HashSet<string>(Paths);Scan(candidates,extracted,2);
            JavaInfo verified=null;foreach(string e in candidates){verified=Probe(e);if(verified!=null)break;}
            if(verified==null)throw new Exception("Extracted Java is not a compatible Java 21 x64 runtime.");
            string relative=verified.Exe.Substring(extracted.Length+1);Directory.Move(extracted,dest);verified.Exe=Path.Combine(dest,relative);
            Console.WriteLine("Installed private Java " + verified.Raw);return verified;
        } finally {try{Directory.Delete(work,true);}catch{}}
    }
    static void SelfTest(){
        string good="    java.version = 21.0.13\n    sun.arch.data.model = 64\n    os.arch = amd64\n";
        if(Parse(good,"java.exe")==null||Parse(good.Replace("21.","17."),"java.exe")!=null||Parse(good.Replace("64","32"),"java.exe")!=null)throw new Exception("Version validation failed");
        if(Allowed(new Uri("http://github.com/"+Repo))||Allowed(new Uri("https://evil.example/"))||!Allowed(new Uri("https://github.com"+Repo+"jdk-21/foo.zip")))throw new Exception("URL validation failed");
        bool blocked=false;try{SafeEntry(root,"../evil.exe");}catch{blocked=true;}if(!blocked)throw new Exception("ZIP traversal validation failed");
        Console.WriteLine("PASS: Java 21 x64, trusted HTTPS URLs, ZIP traversal");
    }
}
