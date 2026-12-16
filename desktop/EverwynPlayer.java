import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.io.*;
import java.net.URI;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public final class EverwynPlayer {
    static final Color BG=new Color(23,21,31), PANEL=new Color(36,32,49), INK=new Color(238,232,248), MUTED=new Color(182,170,203), GOLD=new Color(222,181,125), LILAC=new Color(151,119,204);
    final Path root;final PlayerPack pack; JFrame frame; JComboBox<PlayerPack.Stage> stage; JComboBox<String> memory; JTextArea info,news,diagnostics; JLabel current; boolean busy;
    EverwynPlayer(Path root){this.root=root;pack=new PlayerPack(root);}
    JLabel label(String s,int size,Color c){JLabel l=new JLabel(s);l.setForeground(c);l.setFont(new Font("Dialog",Font.PLAIN,size));return l;}
    JPanel area(){JPanel p=new JPanel();p.setBackground(PANEL);p.setBorder(new EmptyBorder(15,15,15,15));p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));return p;}
    JButton button(String name,Runnable action){JButton b=new JButton(name);b.setBackground(PANEL);b.setForeground(INK);b.setFocusPainted(false);b.setBorder(new CompoundBorder(new LineBorder(LILAC),new EmptyBorder(9,12,9,12)));b.addActionListener(e->action.run());return b;}
    JTextArea console(){JTextArea a=new JTextArea();a.setFont(new Font("Dialog",Font.PLAIN,14));a.setBackground(BG);a.setForeground(INK);a.setEditable(false);a.setLineWrap(true);a.setWrapStyleWord(true);a.setBorder(new EmptyBorder(10,10,10,10));return a;}
    void line(JPanel p,String s){JLabel l=label(s,14,MUTED);l.setAlignmentX(Component.LEFT_ALIGNMENT);p.add(l);p.add(Box.createVerticalStrut(8));}
    void bar(JPanel p,JComponent... c){JPanel b=new JPanel(new FlowLayout(FlowLayout.LEFT,7,5));b.setBackground(PANEL);b.setAlignmentX(Component.LEFT_ALIGNMENT);for(JComponent x:c)b.add(x);p.add(b);}
    void scroll(JPanel p,JTextArea a){JScrollPane s=new JScrollPane(a);s.setAlignmentX(Component.LEFT_ALIGNMENT);s.setPreferredSize(new Dimension(690,245));p.add(s);}
    PlayerPack.Stage chosen(){return (PlayerPack.Stage)stage.getSelectedItem();}
    void output(String s){info.setText(s);info.setCaretPosition(0);}
    void error(Exception e){output("Операция остановлена: "+e.getMessage());JOptionPane.showMessageDialog(frame,e.getMessage(),"Everwyn",JOptionPane.WARNING_MESSAGE);}
    <T>void task(String caption,Callable<T> work,Consumer<T> finish){
        if(busy){output("Дождись завершения текущей операции.");return;}busy=true;stage.setEnabled(false);current.setText("● "+caption);output(caption);
        new SwingWorker<T,Void>(){
            protected T doInBackground()throws Exception{return work.call();}
            protected void done(){busy=false;stage.setEnabled(true);current.setText("● "+chosen().title());try{finish.accept(get());}catch(Exception ex){Throwable e=ex.getCause()==null?ex:ex.getCause();output("Операция остановлена: "+e.getMessage()+"\nУже проверенные файлы не удалены.");}}
        }.execute();
    }
    void browse(String s){try{Desktop.getDesktop().browse(URI.create(s));}catch(Exception e){JOptionPane.showMessageDialog(frame,s);}}
    void openFolder(){try{Desktop.getDesktop().open(pack.prepare(chosen()).toFile());}catch(Exception e){error(e);}}
    void copyPath(){try{Path d=pack.prepare(chosen());Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(d.toString()),null);output("Путь скопирован:\n"+d+"\nВ Minecraft Launcher → Установки → Игровой каталог.");}catch(Exception e){error(e);}}
    void refresh(){if(busy)return;try{current.setText("● "+chosen().title());output(pack.inventory(chosen())+"\n"+chosen().description());}catch(Exception e){error(e);}}
    void download(){
        PlayerPack.Stage s=chosen();
        if(s.pinnedVersion().isBlank()){output("SWEM: скачай файл со страницы CurseForge, уточни список библиотек именно для этого файла и импортируй официальные JAR.\nАвтоматическая загрузка с CurseForge пока не включена: нужен разрешённый API-ключ.");return;}
        task("Получаем метаданные Modrinth...",()->pack.resolve(s),plan->{
            StringBuilder t=new StringBuilder("Тестовый профиль: "+s.title()+"\n");long size=0;
            for(PlayerPack.Item item:plan){t.append(item.filename()).append(" | ").append(item.version()).append("\n");size+=item.size();}
            t.append("\nВсего ").append(plan.size()).append(" файлов, ").append(size/1048576).append(" МиБ.\nПроверка SHA-512. Это не гарантия совместимости.\nСкачать прямо с Modrinth в отдельный игровой профиль?");
            JTextArea a=new JTextArea(t.toString(),15,62);a.setEditable(false);
            if(JOptionPane.showConfirmDialog(frame,new JScrollPane(a),"Подтверждение загрузки",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)task("Загрузка и проверка хэшей...",()->pack.install(s,plan),this::output);
            else refresh();
        });
    }
    void importJar(){
        if(busy)return;PlayerPack.Stage s=chosen();JFileChooser f=new JFileChooser();f.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Модификация JAR","jar"));if(f.showOpenDialog(frame)!=JFileChooser.APPROVE_OPTION)return;
        Path src=f.getSelectedFile().toPath();
        try{String hash=PlayerPack.digest(src,"SHA-256");if(JOptionPane.showConfirmDialog(frame,"Убедись, что JAR скачан с официальной страницы автора и предназначен для Minecraft 1.21.1 / NeoForge.\n"+src.getFileName()+"\nЛокальный SHA-256: "+hash+"\nДобавить в "+s.title()+"?","Ручной импорт",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)task("Проверяем и копируем JAR...",()->pack.importJar(s,src,hash),this::output);}catch(Exception e){error(e);}
    }
    void play(){
        PlayerPack.Stage s=chosen();
        try{
            Path d=pack.prepare(s);String t="Пока игровой запуск выполняет официальный Minecraft Launcher.\n\n1. Установи NeoForge для Minecraft 1.21.1 по официальной инструкции.\n2. В официальном лаунчере создай установку Everwyn; выбери установленный NeoForge 21.1.x.\n3. Укажи игровой каталог: "+d+"\n4. Выдели разумный объём памяти (например -Xmx"+memory.getSelectedItem()+"G, если позволяет ПК).\n5. Войди в Microsoft в официальном Minecraft Launcher и нажми Играть.\n\nEverwyn не запрашивает пароль или токен и не подменяет авторизацию.";
            JTextArea help=new JTextArea(t,14,65);help.setLineWrap(true);help.setWrapStyleWord(true);help.setEditable(false);int n=JOptionPane.showOptionDialog(frame,new JScrollPane(help),"Запуск "+s.title(),JOptionPane.DEFAULT_OPTION,JOptionPane.INFORMATION_MESSAGE,null,new Object[]{"Скопировать путь","Инструкция NeoForge","Minecraft Launcher","Закрыть"},"Скопировать путь");
            if(n==0)copyPath();else if(n==1)browse("https://docs.neoforged.net/user/docs/client/");else if(n==2)browse("https://www.minecraft.net/download");
        }catch(Exception e){error(e);}
    }
    void ui()throws Exception{
        frame=new JFrame("EVERWYN • Лаунчер игрока 0.6 ALPHA");frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new java.awt.event.WindowAdapter(){public void windowClosing(java.awt.event.WindowEvent e){if(busy)JOptionPane.showMessageDialog(frame,"Дождись окончания операции.");else frame.dispose();}});
        UIManager.put("TabbedPane.selected",PANEL);UIManager.put("TabbedPane.background",BG);UIManager.put("TabbedPane.foreground",INK);
        JPanel shell=new JPanel(new BorderLayout(10,10));shell.setBackground(BG);shell.setBorder(new EmptyBorder(12,12,12,12));frame.setContentPane(shell);
        JPanel header=new JPanel(new BorderLayout());header.setBackground(PANEL);JPanel heading=area();
        heading.add(label("E V E R W Y N",32,GOLD));heading.add(label("PLAYER EDITION    /    0.6 ALPHA",13,MUTED));current=label("● Подготовка профиля",14,LILAC);heading.add(Box.createVerticalStrut(10));heading.add(current);header.add(heading,BorderLayout.CENTER);
        Path hero=root.resolve("assets/hero.jpg");if(Files.isRegularFile(hero)){ImageIcon i=new ImageIcon(hero.toString());if(i.getIconWidth()>0)header.add(new JLabel(new ImageIcon(i.getImage().getScaledInstance(330,125,Image.SCALE_SMOOTH))),BorderLayout.EAST);}
        shell.add(header,BorderLayout.NORTH);
        JTabbedPane tabs=new JTabbedPane();shell.add(tabs,BorderLayout.CENTER);
        JPanel home=area();line(home,"Minecraft 1.21.1  •  NeoForge 21.1.x  •  Java 21 x64");line(home,"Выбери отдельную тестовую сборку, подготовь моды и запусти официальный клиент.");
        stage=new JComboBox<>(PlayerPack.STAGES.toArray(PlayerPack.Stage[]::new));stage.addActionListener(e->refresh());bar(home,stage,button("Подготовить сборку",this::download),button("Импорт JAR",this::importJar));
        memory=new JComboBox<>(new String[]{"2","4","6","8","12"});memory.setSelectedItem("4");bar(home,label("Память (ГиБ)",14,MUTED),memory,button("Играть — инструкция",this::play),button("Папка игры",this::openFolder),button("Копировать путь",this::copyPath));
        info=console();scroll(home,info);bar(home,button("Обновить список",this::refresh));tabs.addTab("Мои сборки",home);
        JPanel account=area();line(account,"Сайт и регистрация Everwyn");line(account,"Вход Microsoft выполняется через официальный Minecraft Launcher. Пароли здесь не вводятся.");
        bar(account,button("Сайт Everwyn",()->browse("https://everwyn-world.elvenflame16384.chatgpt.site")),button("Minecraft Launcher",()->browse("https://www.minecraft.net/download")));
        line(account,"Реальный аккаунт Everwyn, чат и сетевой профиль ещё не подключены.");
        tabs.addTab("Аккаунт",account);
        JPanel sources=area();line(sources,"Официальные страницы модов и библиотек");
        bar(sources,button("Book of Dragons",()->browse("https://modrinth.com/mod/book-of-dragons/version/j1PQ6mlI")),button("FAUNA Engine",()->browse("https://modrinth.com/mod/fauna-engine")));
        bar(sources,button("SWEM",()->browse("https://www.curseforge.com/minecraft/mc-mods/swem/files/9156395")),button("GeckoLib",()->browse("https://www.curseforge.com/minecraft/mc-mods/geckolib")),button("playerAnimator",()->browse("https://www.curseforge.com/minecraft/mc-mods/playeranimator")));
        bar(sources,button("Farmer's Delight",()->browse("https://modrinth.com/mod/farmers-delight/version/opCbq7uB")),button("NeoForge",()->browse("https://neoforged.net/")));
        line(sources,"Моды из CurseForge пока скачиваются пользователем с оригинальных страниц.");line(sources,"В составе архивов нет чужих JAR, токенов, файлов Minecraft или прав на сервер.");
        tabs.addTab("Источники",sources);
        JPanel settings=area();line(settings,"Java и локальная установка");diagnostics=console();diagnostics.setText("Java: "+System.getProperty("java.version")+"\nJava home: "+System.getProperty("java.home")+"\nОС: "+System.getProperty("os.name")+" "+System.getProperty("os.arch")+"\nEverwyn: "+root+"\n\nВ профиле игры используй указанную отдельно Java 21.");scroll(settings,diagnostics);
        bar(settings,button("Обновить Java",()->{try{Desktop.getDesktop().open(root.resolve("Update-Java.cmd").toFile());}catch(Exception e){JOptionPane.showMessageDialog(frame,e.getMessage());}}),button("Инструкция NeoForge",()->browse("https://docs.neoforged.net/user/docs/client/")));
        tabs.addTab("Настройки",settings);
        JPanel newsPanel=area();news=console();news.setText("Everwyn 0.6 Alpha\n\nПервый этап — независимые тестовые профили драконов, лошадей и кулинарии.\n\nЖивой сервер и игровой чат пока не подключены.\nПроверим сборку и согласуем точный NeoForge перед сетевой игрой.");scroll(newsPanel,news);tabs.addTab("Новости",newsPanel);
        frame.setSize(1000,650);frame.setMinimumSize(new Dimension(800,530));frame.setLocationRelativeTo(null);refresh();frame.setVisible(true);
    }
    public static void main(String[] args)throws Exception{
        if(args.length>0&&args[0].equals("--self-test")){PlayerPack.selfTest();return;}
        Path path=Path.of(System.getProperty("user.dir")).toAbsolutePath().normalize();
        SwingUtilities.invokeLater(()->{try{new EverwynPlayer(path).ui();}catch(Exception e){JOptionPane.showMessageDialog(null,e.getMessage(),"Everwyn",JOptionPane.ERROR_MESSAGE);}});
    }
}
