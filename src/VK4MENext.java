import javax.microedition.midlet.*;
import javax.microedition.lcdui.*;
import javax.microedition.io.*;
import javax.microedition.rms.*;
import java.io.*;
import java.lang.reflect.*;

public class VK4MENext extends MIDlet implements CommandListener {
    private Display display;
    private MenuCanvas home;
    private TextBox viewer;
    private Form loginForm;
    private Form musicForm;
    private TextField tokenField;
    private TextField streamField;
    private StringItem playerStatus;
    private String token = "";
    private Command openCommand, backCommand, saveCommand, exitCommand;
    private Command drawerCommand, playCommand, stopCommand;
    private AudioEngine audio;

    private static final String API = "https://api.vk.com/method/";
    private static final String VERSION = "5.199";
    private static final String STORE = "VK4ME_TOKEN";
    private static final String[] ITEMS = {
        "Новости", "Сообщения", "Друзья", "Мой профиль",
        "Фотографии", "Музыка", "Настройки", "Выход"
    };

    public void startApp() {
        display = Display.getDisplay(this);
        token = loadToken();
        audio = new AudioEngine();
        exitCommand = new Command("Выход", Command.EXIT, 2);
        openCommand = new Command("Открыть", Command.OK, 1);
        drawerCommand = new Command("Меню", Command.SCREEN, 1);
        backCommand = new Command("Назад", Command.BACK, 1);
        playCommand = new Command("Играть", Command.OK, 1);
        stopCommand = new Command("Стоп", Command.STOP, 1);
        saveCommand = new Command("Войти", Command.OK, 1);
        if (token.length() == 0) showLogin(); else showMenu();
    }

    private void showLogin() {
        loginForm = new Form("VK4ME NEXT");
        loginForm.append("VK для Nokia\n\nВведи токен доступа VK:");
        tokenField = new TextField("Токен:", token, 1000, TextField.ANY);
        loginForm.append(tokenField);
        loginForm.addCommand(saveCommand);
        loginForm.addCommand(exitCommand);
        loginForm.setCommandListener(this);
        display.setCurrent(loginForm);
    }

    private void showMenu() {
        home = new MenuCanvas();
        home.addCommand(drawerCommand);
        home.addCommand(exitCommand);
        home.setCommandListener(this);
        display.setCurrent(home);
    }

    public void commandAction(Command c, Displayable s) {
        if (c == exitCommand) {
            if (audio != null) audio.stop();
            destroyApp(true);
            notifyDestroyed();
            return;
        }
        if (s == loginForm && c == saveCommand) {
            token = tokenField.getString().trim();
            if (token.length() == 0) { showText("Введи токен доступа."); return; }
            if (saveToken(token)) showMenu(); else showText("Ошибка сохранения токена.");
            return;
        }
        if (s == home && c == drawerCommand) {
            home.toggleDrawer();
            return;
        }
        if (s == musicForm) {
            if (c == playCommand) {
                String url = streamField.getString().trim();
                if (url.length() == 0) { updatePlayerStatus("Укажи прямую ссылку на аудио."); return; }
                audio.play(url);
                updatePlayerStatus("Подключение к аудио...");
                return;
            }
            if (c == stopCommand) {
                audio.stop();
                updatePlayerStatus("Остановлено");
                return;
            }
            if (c == backCommand) { showMenu(); return; }
        }
        if (s == viewer && c == backCommand) { showMenu(); return; }
    }

    private void openItem(int index) {
        if (index == 0) request("newsfeed.get?filters=post&count=10");
        else if (index == 1) request("messages.getConversations?count=15");
        else if (index == 2) request("friends.get?count=50&fields=first_name,last_name");
        else if (index == 3) request("users.get?fields=photo_100,city");
        else if (index == 4) request("photos.get?album_id=profile&count=20");
        else if (index == 5) showMusic();
        else if (index == 6) showSettings();
        else { if (audio != null) audio.stop(); destroyApp(true); notifyDestroyed(); }
    }

    private void showSettings() {
        Form f = new Form("Настройки");
        f.append("Вход: только по токену VK\n");
        f.append("Плеер работает отдельно от интерфейса.\n");
        Command back = new Command("Назад", Command.BACK, 1);
        f.addCommand(back); f.setCommandListener(this);
        display.setCurrent(f);
        viewer = null;
        backCommand = back;
        // Common back handler below returns to the main menu.
    }

    private void showMusic() {
        musicForm = new Form("Музыкальный плеер");
        musicForm.append("Вставь прямую HTTP/HTTPS-ссылку на аудиофайл.\n");
        streamField = new TextField("URL:", "", 1000, TextField.URL);
        musicForm.append(streamField);
        playerStatus = new StringItem("Состояние:", "Ожидание");
        musicForm.append(playerStatus);
        musicForm.addCommand(playCommand);
        musicForm.addCommand(stopCommand);
        musicForm.addCommand(backCommand);
        musicForm.addCommand(exitCommand);
        musicForm.setCommandListener(this);
        display.setCurrent(musicForm);
    }

    private void updatePlayerStatus(final String value) {
        if (display == null) return;
        display.callSerially(new Runnable() {
            public void run() {
                if (playerStatus != null) playerStatus.setText(value);
            }
        });
    }

    private void request(final String method) {
        showText("Подключение к VK...\nЗагрузка...");
        Thread worker = new Thread(new Runnable() {
            public void run() {
                HttpConnection con = null;
                InputStream in = null;
                try {
                    String url = API + method + "&access_token=" + encode(token) + "&v=" + VERSION;
                    con = (HttpConnection)Connector.open(url);
                    con.setRequestMethod(HttpConnection.GET);
                    con.setRequestProperty("Connection", "close");
                    int status = con.getResponseCode();
                    if (status < 200 || status >= 300) throw new IOException("HTTP " + status);
                    in = con.openInputStream();
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    byte[] buffer = new byte[512];
                    int count, total = 0;
                    while ((count = in.read(buffer)) != -1) {
                        out.write(buffer, 0, count);
                        total += count;
                        if (total >= 20000) break;
                    }
                    final String result = new String(out.toByteArray(), "UTF-8");
                    display.callSerially(new Runnable() { public void run() { showText(result); }});
                } catch (Exception e) {
                    final String error = e.toString();
                    display.callSerially(new Runnable() { public void run() { showText("Ошибка:\n" + error); }});
                } finally {
                    try { if (in != null) in.close(); } catch (Exception ignored) {}
                    try { if (con != null) con.close(); } catch (Exception ignored) {}
                }
            }
        });
        worker.start();
    }

    private void showText(String text) {
        viewer = new TextBox("VK4ME NEXT", text, 12000, TextField.ANY);
        viewer.addCommand(backCommand);
        viewer.addCommand(exitCommand);
        viewer.setCommandListener(this);
        display.setCurrent(viewer);
    }

    private String encode(String value) {
        try {
            byte[] data = value.getBytes("UTF-8");
            StringBuffer result = new StringBuffer();
            String hex = "0123456789ABCDEF";
            for (int i = 0; i < data.length; i++) {
                int b = data[i] & 255;
                if ((b >= 65 && b <= 90) || (b >= 97 && b <= 122) ||
                    (b >= 48 && b <= 57) || b == 45 || b == 46 || b == 95 || b == 126)
                    result.append((char)b);
                else { result.append('%'); result.append(hex.charAt(b >> 4)); result.append(hex.charAt(b & 15)); }
            }
            return result.toString();
        } catch (Exception e) { return value; }
    }

    private String loadToken() {
        RecordStore store = null;
        try {
            store = RecordStore.openRecordStore(STORE, true);
            if (store.getNumRecords() > 0) return new String(store.getRecord(1), "UTF-8");
        } catch (Exception e) {
        } finally {
            try { if (store != null) store.closeRecordStore(); } catch (Exception ignored) {}
        }
        return "";
    }

    private boolean saveToken(String value) {
        RecordStore store = null;
        try {
            store = RecordStore.openRecordStore(STORE, true);
            byte[] data = value.getBytes("UTF-8");
            if (store.getNumRecords() > 0) store.setRecord(1, data, 0, data.length);
            else store.addRecord(data, 0, data.length);
            return true;
        } catch (Exception e) { return false; }
        finally { try { if (store != null) store.closeRecordStore(); } catch (Exception ignored) {} }
    }

    private class MenuCanvas extends Canvas {
        private boolean drawer = false;
        private int selected = 0;
        private int offset = 0;
        private Font font = Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL);
        private Font bold = Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_MEDIUM);

        MenuCanvas() { setTitle("VK4ME NEXT"); }

        void toggleDrawer() { drawer = !drawer; repaint(); }
        protected void paint(Graphics g) {
            int w = getWidth(), h = getHeight();
            g.setColor(245, 247, 250); g.fillRect(0, 0, w, h);
            g.setColor(0, 119, 255); g.fillRect(0, 0, w,  thirty());
            g.setColor(255,255,255); g.setFont(bold); g.drawString("VK4ME NEXT", 8, 8, Graphics.TOP|Graphics.LEFT);
            g.setColor(40,40,40); g.setFont(font);
            g.drawString("Нажми «Меню» для разделов", 10, 56, Graphics.TOP|Graphics.LEFT);
            g.drawString("Музыка продолжает играть", 10, 78, Graphics.TOP|Graphics.LEFT);
            if (drawer) {
                g.setColor(0,0,0); g.fillRect(0, 0, w, h);
                g.setColor(250,250,250); g.fillRect(0, 0, Math.min(194,w), h);
                g.setColor(0,119,255); g.fillRect(0,0,Math.min(194,w), forty());
                g.setColor(255,255,255); g.setFont(bold); g.drawString("VK4ME", 10, 8, Graphics.TOP|Graphics.LEFT);
                g.setFont(font);
                for (int i=0;i<ITEMS.length;i++) {
                    int y = forty() + i*29;
                    if (y > h-20) break;
                    if (i==selected) { g.setColor(220,235,255); g.fillRect(0,y,Math.min(194,w),29); }
                    g.setColor(35,45,60); g.drawString(ITEMS[i], 12, y+7, Graphics.TOP|Graphics.LEFT);
                    g.setColor(225,230,235); g.drawLine(8,y+28,Math.min(186,w-4),y+28);
                }
            }
        }
        private int thirty() { return 36; }
        private int forty() { return 42; }
        protected void keyPressed(int keyCode) {
            int action = getGameAction(keyCode);
            if (!drawer) {
                if (action == FIRE || keyCode == KEY_NUM5 || keyCode == KEY_NUM0) toggleDrawer();
                return;
            }
            if (action == UP && selected > 0) { selected--; repaint(); }
            else if (action == DOWN && selected < ITEMS.length-1) { selected++; repaint(); }
            else if (action == FIRE || keyCode == KEY_NUM5) {
                drawer = false; repaint(); openItem(selected);
            } else if (action == LEFT || action == GAME_A) { drawer = false; repaint(); }
        }
        protected void pointerPressed(int x, int y) {
            if (!drawer) { toggleDrawer(); return; }
            if (y >= forty()) {
                int item = (y-forty())/29;
                if (item >= 0 && item < ITEMS.length) { selected=item; drawer=false; repaint(); openItem(item); }
            } else { drawer=false; repaint(); }
        }
    }

    /*
     * MMAPI is accessed by reflection so the MIDlet still compiles on devices
     * whose build SDK omits JSR-135. All potentially blocking media operations
     * run on a worker thread, never on the LCDUI event thread.
     */
    private class AudioEngine {
        private Object player;
        private Thread worker;
        private boolean stopRequested = false;

        synchronized void play(final String url) {
            stopRequested = true;
            final Object old = player;
            player = null;
            if (old != null) closePlayer(old);
            stopRequested = false;
            worker = new Thread(new Runnable() {
                public void run() { startPlayer(url); }
            });
            worker.start();
        }

        private void startPlayer(String url) {
            Object p = null;
            try {
                Class manager = Class.forName("javax.microedition.media.Manager");
                Method create = manager.getMethod("createPlayer", new Class[] { String.class });
                p = create.invoke(null, new Object[] { url });
                synchronized (this) { if (stopRequested) { closePlayer(p); return; } player = p; }
                p.getClass().getMethod("realize", new Class[0]).invoke(p, new Object[0]);
                p.getClass().getMethod("prefetch", new Class[0]).invoke(p, new Object[0]);
                synchronized (this) { if (stopRequested) { closePlayer(p); return; } }
                p.getClass().getMethod("start", new Class[0]).invoke(p, new Object[0]);
                updatePlayerStatus("Воспроизведение");
            } catch (Exception e) {
                if (p != null) closePlayer(p);
                final String message = "Плеер: " + rootMessage(e);
                updatePlayerStatus(message);
            }
        }

        synchronized void stop() {
            stopRequested = true;
            final Object p = player;
            player = null;
            if (p != null) {
                Thread stopper = new Thread(new Runnable() {
                    public void run() { closePlayer(p); }
                });
                stopper.start();
            }
        }

        private void closePlayer(final Object p) {
            try { p.getClass().getMethod("stop", new Class[0]).invoke(p, new Object[0]); } catch (Exception ignored) {}
            try { p.getClass().getMethod("deallocate", new Class[0]).invoke(p, new Object[0]); } catch (Exception ignored) {}
            try { p.getClass().getMethod("close", new Class[0]).invoke(p, new Object[0]); } catch (Exception ignored) {}
        }

        private String rootMessage(Exception e) {
            Throwable t = e;
            if (e instanceof InvocationTargetException) {
                Throwable cause = ((InvocationTargetException)e).getTargetException();
                if (cause != null) t = cause;
            }
            return t.toString();
        }
    }

    public void pauseApp() { }
    public void destroyApp(boolean unconditional) {
        if (audio != null) audio.stop();
    }
}
