import javax.microedition.midlet.*;
import javax.microedition.lcdui.*;
import javax.microedition.io.*;
import javax.microedition.rms.*;
import javax.microedition.media.*;
import javax.microedition.media.control.RecordControl;
import javax.microedition.media.control.VideoControl;
import java.io.*;
import java.util.Hashtable;
import java.util.Vector;

public class VK4MENext extends MIDlet
        implements CommandListener, ItemCommandListener, ItemStateListener {

    private Display display;
    private List menu;
    private VKMenuCanvas menuCanvas;
    private String currentAvatarUrl = "";
    private Command avatarOpenCommand;
    private TextBox viewer;
    private Form loginForm;
    private Form profileForm;
    private String currentProfileId = "";
    private Command profilePhotosCommand;
    private Command profileWallCommand;
    private Command profileMessageCommand;
    private Command profileFriendsCommand;
    private Command profileAlbumsCommand;
    private Command createWallPostCommand;
    private Command wallPostBackCommand;
    private boolean ownProfileView = false;
    private Command openAlbumCommand;
    private Command postLikeCommand;
    private Command addFriendCommand;
    private Command photoLikeCommand;
    private Command addCommentCommand;
    private Form commentForm;
    private TextField commentField;
    private Vector photoIds = new Vector();
    private Vector photoOwnerIds = new Vector();
    private List albumList;
    private Vector albumIds = new Vector();
    private String currentAlbumOwnerId = "";
    private Command postCommentsCommand;
    private Form profileWallForm;
    private Vector wallPostItems = new Vector();
    private Vector wallPostIds = new Vector();
    private Vector wallPostOwnerIds = new Vector();
    private Vector feedActionItems = new Vector();
    private Vector feedActionPostIds = new Vector();
    private Vector feedActionOwnerIds = new Vector();
    private String currentCommentsPostId = "";
    private String currentCommentsOwnerId = "";

    private TextField tokenField;
    private TextField peerField;
    private TextField messageField;
    private TextField searchField;
    private TextField voicePeerField;
    private TextField voicePathField;
    private Form voiceForm;
    private Command voiceCommand;
    private Command recordStartCommand;
    private Command recordStopCommand;
    private Player voiceRecorder;
    private RecordControl voiceRecordControl;
    private ByteArrayOutputStream recordedVoice;
    private Form searchForm;
    private Form groupSearchForm;
    private TextField groupSearchField;
    private Form wallPostForm;
    private TextField wallPostField;
    private List photoList;
    private List userList;
    private Form userCardsForm;
    private Vector profileCardItems = new Vector();
    private Vector profileCardIds = new Vector();
    private List friendList;
    private Vector friendIds = new Vector();
    private Vector userIds = new Vector();
    private Vector groupIds = new Vector();
    private List groupList;
    private Command openGroupCommand;
    private Command openUserCommand;
    private Command openConversationCommand;
    private Command replyCommand;
    private List conversationList;
    private Vector conversationPeerIds = new Vector();
    private String currentDialogPeer = "";
    private String currentGroupId = "";
    private Vector photoUrls = new Vector();
    private Vector photoLabels = new Vector();
    private Command photoOpenCommand;
    private Command videoAttachmentOpenCommand;
    private Vector feedVideoThumbImages = new Vector();
    private Vector feedVideoTargetUrls = new Vector();
    private Command feedAudioOpenCommand;
    private Vector feedAudioItems = new Vector();
    private Vector feedAudioUrls = new Vector();
    private Command nextPageCommand;
    private int pageOffset = 0;
    private String pagedMethod = null;
    private Form peerForm;
    private Form sendForm;
    private Command submitCommand;
    private Command refreshCommand;
    private Command newsNextCommand;
    private String newsNextFrom = "";
    private Form newsForm;
    private Vector feedPhotoImages = new Vector();
    private boolean newsRequestInProgress = false;
    private boolean newsAppendMode = false;
    private Form groupFeedForm;
    private Command groupNextCommand;
    private int groupWallOffset = 0;
    private boolean groupAppendMode = false;
    private boolean groupRequestInProgress = false;
    private PhotoViewerCanvas photoViewerCanvas;
    private Command photoNextCommand;
    private Command photoPreviousCommand;
    private Command photoBackCommand;
    private Form downloadForm;
    private StringItem downloadStatus;
    private Gauge downloadGauge;
    private List videoList;
    private Vector videoStreamUrls = new Vector();
    private Vector videoWebUrls = new Vector();
    private Vector videoTitles = new Vector();
    private Command openVideoCommand;
    private Command videoWebCommand;
    private Command videoStopCommand;
    private Command videoPauseCommand;
    private Command videoResumeCommand;
    private Command videoExternalCommand;
    private boolean videoPaused = false;
    private String currentVideoWebUrl = "";
    private String currentVideoStreamUrl = "";
    private Player videoPlayer;
    private VideoControl videoControl;
    private Form videoPlayerForm;
    private Canvas videoDirectCanvas;
    private Form musicForm;
    private TextField musicUrlField;
    private StringItem musicStatus;
    private Player musicPlayer;
    private Command musicPlayCommand;
    private Command musicPauseCommand;
    private Command musicStopCommand;
    private boolean musicPaused = false;
    private long musicResumePosition = -1;
    private Gauge musicProgressGauge;
    private StringItem musicTimeLabel;
    private StringItem musicTrackName;
    private Command musicPreviousCommand;
    private Command musicNextCommand;
    private int musicCurrentIndex = -1;
    private long musicDurationMicros = -1;
    private boolean musicProgressRunning = false;
    private boolean musicAdvancePending = false;
    private Thread musicProgressThread;
    private List musicList;
    private Vector musicTrackLabels = new Vector();
    private Vector musicTrackUrls = new Vector();
    private Vector musicTrackRefs = new Vector();
    private Command musicLibraryPlayCommand;
    private Command musicRefreshCommand;
    private Command musicLinkCommand;

    private String currentMethod = null;
    private String token = "";
    private static final String PREF_STORE = "VK4ME_PREFS";
    private static final String FEED_CACHE_STORE = "VK4ME_FEED_CACHE";
    private static final int FEED_CACHE_CHUNK_BYTES = 16000;
    private boolean cacheEnabled = true;
    private int feedPostCount = 10;
    private int feedPhotoLimit = 2;
    private int themeMode = 0; // 0 VK blue, 1 light, 2 dark
    private int textSizeMode = 0; // 0 small, 1 medium, 2 large
    private int imageQuality = 1; // 0 low, 1 normal, 2 high
    private int accentMode = 0, cardStyle = 0, controlScale = 1, surfaceMode = 0;
    private long totalTrafficBytes = 0;
    private int totalFeedPosts = 0;
    private Vector recentTraffic = new Vector(), recentActivity = new Vector();

    private Command openCommand;
    private Command backCommand;
    private Command saveCommand;
    private Command exitCommand;
    private Command drawerCommand;

    private static final String API =
        "https://api.vk.com/method/";

    private static final String VERSION = "5.199";
    private static final String STORE = "VK4ME_TOKEN";

    private static final String[] ITEMS = {
        "Новости",
        "Сообщения",
        "Непрочитанные",
        "Открыть диалог",
        "Написать сообщение",
        "Друзья",
        "Поиск пользователей",
        "Мой профиль",
        "Фотографии",
        "Мои сообщества",
        "Уведомления",
        "Поиск сообществ",
        "Музыка",
        "Голосовое сообщение (OGG)",
        "Настройки",
        "Статистика",
        "Видео",
        "Выход"
    };

    public void startApp() {
        display = Display.getDisplay(this);

        token = loadToken();
        loadPreferences();

        exitCommand = new Command(
            "Выход", Command.EXIT, 2);
        drawerCommand = new Command("Меню", Command.SCREEN, 1);

        openCommand = new Command(
            "Открыть", Command.OK, 1);
        submitCommand = new Command("Продолжить", Command.OK, 1);
        refreshCommand = new Command("Обновить", Command.SCREEN, 2);
        photoOpenCommand = new Command("Открыть фото", Command.OK, 1);
        videoAttachmentOpenCommand = new Command("Смотреть видео", Command.OK, 1);
        feedAudioOpenCommand = new Command("Воспроизвести трек", Command.OK, 1);
        musicLibraryPlayCommand = new Command("Воспроизвести", Command.OK, 1);
        musicRefreshCommand = new Command("Обновить список", Command.SCREEN, 2);
        musicLinkCommand = new Command("Открыть плеер по ссылке", Command.SCREEN, 3);
        nextPageCommand = new Command("Следующая страница", Command.SCREEN, 3);
        newsNextCommand = new Command("Ещё новости", Command.SCREEN, 3);
        groupNextCommand = new Command("Загрузить ещё ↓", Command.SCREEN, 3);
        voiceCommand = new Command("Отправить файл", Command.OK, 1);
        recordStartCommand = new Command("Начать запись", Command.SCREEN, 2);
        recordStopCommand = new Command("Остановить и отправить", Command.OK, 1);
        openUserCommand = new Command("Профиль", Command.OK, 1);
        openConversationCommand = new Command("Открыть диалог", Command.OK, 1);
        replyCommand = new Command("Ответить", Command.SCREEN, 2);
        openGroupCommand = new Command("Открыть сообщество", Command.OK, 1);
        openVideoCommand = new Command("Смотреть", Command.OK, 1);
        videoWebCommand = new Command("Открыть в браузере", Command.SCREEN, 2);
        videoStopCommand = new Command("Закрыть видео", Command.STOP, 1);
        videoPauseCommand = new Command("Пауза", Command.SCREEN, 1);
        videoResumeCommand = new Command("Продолжить", Command.SCREEN, 1);
        videoExternalCommand = new Command("Открыть в CorePlayer", Command.SCREEN, 2);
        avatarOpenCommand = new Command("Открыть аватар", Command.OK, 1);
        profilePhotosCommand = new Command("Фотографии", Command.SCREEN, 2);
        profileWallCommand = new Command("Стена", Command.SCREEN, 2);
        profileMessageCommand = new Command("Написать", Command.SCREEN, 2);
        profileFriendsCommand = new Command("Друзья", Command.SCREEN, 2);
        profileAlbumsCommand = new Command("Альбомы", Command.SCREEN, 2);
        createWallPostCommand = new Command("Создать запись", Command.SCREEN, 2);
        wallPostBackCommand = new Command("Назад", Command.BACK, 2);
        openAlbumCommand = new Command("Открыть альбом", Command.OK, 1);
        postLikeCommand = new Command("Поставить лайк", Command.SCREEN, 2);
        addFriendCommand = new Command("Добавить в друзья", Command.SCREEN, 2);
        photoLikeCommand = new Command("Поставить лайк", Command.SCREEN, 2);
        addCommentCommand = new Command("Написать комментарий", Command.SCREEN, 2);
        postCommentsCommand = new Command("Комментарии", Command.OK, 1);
        photoNextCommand = new Command("Следующее", Command.SCREEN, 2);
        photoPreviousCommand = new Command("Предыдущее", Command.SCREEN, 2);
        photoBackCommand = new Command("Назад", Command.BACK, 1);

        if (token.length() == 0) {
            showLogin();
        } else {
            showMenu();
            requestNews("newsfeed.get?filters=post&count=" + feedPostCount + "&extended=1");
        }
    }

    private void showLogin() {
        loginForm = new Form("VK4ME NEXT 0.3");

        loginForm.append(
            "VK4ME NEXT 2.0\n\n" +
            "Клиент VK для Nokia\n\n" +
            "Введи токен доступа VK:\n");

        tokenField = new TextField(
            "Токен:",
            token,
            1000,
            TextField.ANY);

        loginForm.append(tokenField);

        saveCommand = new Command(
            "Войти", Command.OK, 1);

        loginForm.addCommand(saveCommand);
        loginForm.addCommand(exitCommand);
        loginForm.setCommandListener(this);

        display.setCurrent(loginForm);
    }


    private class VKMenuCanvas extends Canvas {
        private int selected = 0;
        private int top = 0;
        private boolean drawerOpen = false;
        private int drawerOffset = 0;
        private int drawerWidth() {
            int width = getWidth() - 24;
            if (width > 190) width = 190;
            if (width < 150) width = getWidth();
            return width;
        }
        private String[] marks = {
            "N","M","!","D",">","F","?","P","O",
            "G","!","S","♪","V","*","X","▶","↪"
        };

        protected void paint(Graphics g) {
            int w = getWidth();
            int h = getHeight();
            g.setColor(238,243,249);
            g.fillRect(0,0,w,h);

            g.setColor(0,119,255);
            g.fillRect(0,0,w,54);
            g.setColor(255,255,255);
            g.setFont(Font.getFont(Font.FACE_SYSTEM,Font.STYLE_BOLD,Font.SIZE_LARGE));
            g.drawString("ВКонтакте",12,7,Graphics.TOP|Graphics.LEFT);
            g.setFont(Font.getFont(Font.FACE_SYSTEM,Font.STYLE_PLAIN,Font.SIZE_SMALL));
            g.drawString("VK4ME NEXT",13,32,Graphics.TOP|Graphics.LEFT);
            g.setFont(Font.getFont(Font.FACE_SYSTEM,Font.STYLE_BOLD,Font.SIZE_LARGE));
            g.drawString("≡",w-29,9,Graphics.TOP|Graphics.LEFT);

            if (!drawerOpen && drawerOffset == 0) {
                g.setColor(80,98,118);
                g.setFont(Font.getFont(Font.FACE_SYSTEM,Font.STYLE_BOLD,Font.SIZE_SMALL));
                g.drawString("ГЛАВНАЯ",14,70,Graphics.TOP|Graphics.LEFT);
                g.setColor(255,255,255);
                g.fillRoundRect(9,94,w-18,62,8,8);
                g.setColor(0,119,255);
                g.setFont(Font.getFont(Font.FACE_SYSTEM,Font.STYLE_BOLD,Font.SIZE_MEDIUM));
                g.drawString("☰  Открыть меню",20,108,Graphics.TOP|Graphics.LEFT);
                g.setColor(70,87,105);
                g.setFont(Font.getFont(Font.FACE_SYSTEM,Font.STYLE_PLAIN,Font.SIZE_SMALL));
                g.drawString("Новости • сообщения • профили",20,135,Graphics.TOP|Graphics.LEFT);
                g.setColor(255,255,255);
                g.fillRoundRect(9,168,w-18,48,8,8);
                g.setColor(45,61,79);
                g.drawString("Выбери раздел в боковой панели",18,184,Graphics.TOP|Graphics.LEFT);
                g.drawString("Клавиши 2/8 — навигация, 5 — открыть",18,199,Graphics.TOP|Graphics.LEFT);
            }

            if (drawerOpen || drawerOffset > 0) {
                int dw = drawerWidth();
                int x = drawerOffset - dw;
                if (x < 0) {
                    g.setColor(35,48,65);
                    g.fillRect(0,54,w,h-76);
                }
                g.setColor(255,255,255);
                g.fillRect(x,54,dw,h-76);
                g.setColor(0,119,255);
                g.fillRect(x,54,dw,38);
                g.setColor(255,255,255);
                g.setFont(Font.getFont(Font.FACE_SYSTEM,Font.STYLE_BOLD,Font.SIZE_SMALL));
                g.drawString("РАЗДЕЛЫ VK",x+10,66,Graphics.TOP|Graphics.LEFT);

                int rowH = 23;
                int visible = (h-76-42)/rowH;
                if (visible < 1) visible = 1;
                if (selected < top) top = selected;
                if (selected >= top+visible) top = selected-visible+1;
                for (int i=top; i<ITEMS.length && i<top+visible; i++) {
                    int y = 94+(i-top)*rowH;
                    if (i == selected) {
                        g.setColor(226,240,255);
                        g.fillRect(x,y,dw,rowH);
                        g.setColor(0,119,255);
                        g.fillRect(x,y,3,rowH);
                    }
                    g.setColor(i == selected ? 0 : 76,
                               i == selected ? 91 : 91,
                               i == selected ? 150 : 108);
                    g.setFont(Font.getFont(Font.FACE_SYSTEM,
                        i == selected ? Font.STYLE_BOLD : Font.STYLE_PLAIN,
                        Font.SIZE_SMALL));
                    g.drawString(marks[i],x+10,y+5,Graphics.TOP|Graphics.LEFT);
                    g.drawString(ITEMS[i],x+29,y+5,Graphics.TOP|Graphics.LEFT);
                }
            }

            g.setColor(0,119,255);
            g.fillRect(0,h-22,w,22);
            g.setColor(255,255,255);
            g.setFont(Font.getFont(Font.FACE_SYSTEM,Font.STYLE_PLAIN,Font.SIZE_SMALL));
            if (drawerOpen || drawerOffset > 0)
                g.drawString("2/8 Выбор   5 Открыть   Назад",5,h-19,Graphics.TOP|Graphics.LEFT);
            else
                g.drawString("Меню                 Выход",5,h-19,Graphics.TOP|Graphics.LEFT);
        }

        void openDrawer() {
            if (!drawerOpen) animateDrawer(true);
        }

        private void animateDrawer(boolean open) {
            int target = open ? drawerWidth() : 0;
            int start = drawerOffset;
            int steps = 5;
            for (int i=1;i<=steps;i++) {
                drawerOffset = start + ((target-start)*i)/steps;
                repaint();
                serviceRepaints();
                try { Thread.sleep(18); } catch (Exception e) {}
            }
            drawerOpen = open;
            drawerOffset = target;
            repaint();
        }

        protected void keyPressed(int keyCode) {
            int action = getGameAction(keyCode);
            if (keyCode == -6 || keyCode == KEY_NUM0) {
                if (!drawerOpen) animateDrawer(true);
                else animateDrawer(false);
                return;
            }
            if (keyCode == -7) {
                if (drawerOpen) animateDrawer(false);
                else { destroyApp(true); notifyDestroyed(); }
                return;
            }
            if (drawerOpen) {
                if (action == UP || keyCode == KEY_NUM2) {
                    if (selected > 0) selected--;
                    repaint();
                } else if (action == DOWN || keyCode == KEY_NUM8) {
                    if (selected < ITEMS.length-1) selected++;
                    repaint();
                } else if (action == FIRE || keyCode == KEY_NUM5) {
                    menu.setSelectedIndex(selected,true);
                    animateDrawer(false);
                    commandAction(openCommand,menu);
                } else if (action == RIGHT || keyCode == KEY_NUM6) {
                    animateDrawer(false);
                }
            } else if (action == FIRE || keyCode == KEY_NUM5 || action == RIGHT) {
                animateDrawer(true);
            }
        }
    }

    private class PhotoViewerCanvas extends Canvas {
        private Vector images;
        private int index;

        PhotoViewerCanvas(Vector values, int start) {
            images = values;
            index = start;
            setFullScreenMode(true);
            addCommand(photoPreviousCommand);
            addCommand(photoNextCommand);
            addCommand(photoBackCommand);
            setCommandListener(VK4MENext.this);
        }

        void move(int delta) {
            if (images == null || images.size() == 0) return;
            index += delta;
            if (index < 0) index = images.size() - 1;
            if (index >= images.size()) index = 0;
            repaint();
        }

        protected void paint(Graphics g) {
            int w = getWidth();
            int h = getHeight();
            g.setColor(0x000000);
            g.fillRect(0, 0, w, h);
            if (images == null || images.size() == 0) {
                g.setColor(0xFFFFFF);
                g.drawString("Фото недоступно", w / 2, h / 2, Graphics.HCENTER | Graphics.BASELINE);
                return;
            }
            Image image = (Image)images.elementAt(index);
            int x = (w - image.getWidth()) / 2;
            int y = (h - image.getHeight()) / 2;
            g.drawImage(image, x, y, Graphics.TOP | Graphics.LEFT);
            g.setColor(0xFFFFFF);
            g.drawString((index + 1) + " / " + images.size(), w / 2, h - 4, Graphics.HCENTER | Graphics.BOTTOM);
        }

        protected void keyPressed(int keyCode) {
            int action = getGameAction(keyCode);
            if (action == LEFT || keyCode == KEY_NUM4) move(-1);
            else if (action == RIGHT || keyCode == KEY_NUM6) move(1);
        }
    }

    public void commandAction(Command command, Item item) {
        if (command == openUserCommand && item instanceof CustomItem) {
            int profileIndex = profileCardItems.indexOf(item);
            if (profileIndex >= 0 && profileIndex < profileCardIds.size()) {
                ownProfileView = false;
                request("users.get?user_ids=" + encode((String)profileCardIds.elementAt(profileIndex)) + "&fields=photo_max_orig,photo_400_orig,photo_max,photo_200_orig,photo_200,photo_100,city,status,bdate,online,online_mobile,last_seen,domain,home_town,site,about,activities,interests,books,movies,music,relation,followers_count,counters,can_write_private_message,is_closed,verified");
                return;
            }
        }
        if ((command == postLikeCommand || command == postCommentsCommand) && item instanceof StringItem) {
            int feedIndex = feedActionItems.indexOf(item);
            if (feedIndex >= 0 && feedIndex < feedActionPostIds.size() && feedIndex < feedActionOwnerIds.size()) {
                String owner = (String)feedActionOwnerIds.elementAt(feedIndex);
                String post = (String)feedActionPostIds.elementAt(feedIndex);
                if (command == postLikeCommand) request("likes.add?type=post&owner_id=" + encode(owner) + "&item_id=" + encode(post));
                else { currentCommentsOwnerId = owner; currentCommentsPostId = post; request("wall.getComments?owner_id=" + encode(owner) + "&post_id=" + encode(post) + "&count=30&extended=1&thread_items_count=10"); }
                return;
            }
        }
        if (command == postLikeCommand && item instanceof StringItem) {
            int index = wallPostItems.indexOf(item);
            if (index >= 0 && index < wallPostIds.size() && index < wallPostOwnerIds.size()) {
                request("likes.add?type=post&owner_id=" +
                    encode((String)wallPostOwnerIds.elementAt(index)) +
                    "&item_id=" + encode((String)wallPostIds.elementAt(index)));
            }
            return;
        }
        if (command == postCommentsCommand && item instanceof StringItem) {
            int index = wallPostItems.indexOf(item);
            if (index >= 0 && index < wallPostIds.size()) {
                currentCommentsPostId = (String)wallPostIds.elementAt(index);
                currentCommentsOwnerId = (String)wallPostOwnerIds.elementAt(index);
                request("wall.getComments?owner_id=" + encode(currentCommentsOwnerId) +
                    "&post_id=" + encode(currentCommentsPostId) +
                    "&count=30&extended=1&thread_items_count=10");
            }
            return;
        }
        if (command == feedAudioOpenCommand && item instanceof StringItem) {
            int index = feedAudioItems.indexOf(item);
            if (index >= 0 && index < feedAudioUrls.size()) {
                String url = (String)feedAudioUrls.elementAt(index);
                showMusicForm(); musicUrlField.setString(url); playMusicStream(url);
            }
            return;
        }
        if (command == videoAttachmentOpenCommand && item instanceof ImageItem) {
            Image selected = ((ImageItem)item).getImage();
            int index = feedVideoThumbImages.indexOf(selected);
            if (index >= 0 && index < feedVideoTargetUrls.size()) {
                String target = (String)feedVideoTargetUrls.elementAt(index);
                if (target.length() > 0) openVideoInCorePlayer(target);
                else showText("Ссылка на просмотр видео недоступна.");
            }
            return;
        }
        if (command == photoOpenCommand && item instanceof LazyFeedPhotoItem) {
            openLazyPhotoViewer((LazyFeedPhotoItem)item);
            return;
        }
        if (command == photoOpenCommand && item instanceof ImageItem) {
            Image selected = ((ImageItem)item).getImage();
            int index = feedPhotoImages.indexOf(selected);
            if (index < 0) index = 0;
            openPhotoViewer(index);
        }
    }

    private void openPhotoViewer(int index) {
        if (feedPhotoImages.size() == 0) return;
        photoViewerCanvas = new PhotoViewerCanvas(feedPhotoImages, index);
        display.setCurrent(photoViewerCanvas);
    }

    private void beginDownloadProgress(final String label) {
        display.callSerially(new Runnable() {
            public void run() {
                downloadForm = new Form("Загрузка");
                downloadStatus = new StringItem(null, label + "\nПодключение...");
                downloadGauge = new Gauge("Сеть", false, Gauge.INDEFINITE, Gauge.CONTINUOUS_RUNNING);
                downloadForm.append(downloadStatus);
                downloadForm.append(downloadGauge);
                downloadForm.addCommand(new Command("Скрыть", Command.BACK, 1));
                downloadForm.setCommandListener(new CommandListener() {
                    public void commandAction(Command c, Displayable d) {
                        if (viewer != null) display.setCurrent(viewer);
                        else if (menuCanvas != null) display.setCurrent(menuCanvas);
                        else display.setCurrent(menu);
                    }
                });
                display.setCurrent(downloadForm);
            }
        });
    }

    private void updateDownloadProgress(final String label, final long received,
                                        final long expected, final int attempt,
                                        final String state) {
        final String message;
        if (expected > 0) {
            message = label + "\nПолучено: " + (received / 1024) + " КБ из " +
                (expected / 1024) + " КБ\nПопытка: " + attempt + "/4\n" + state;
        } else {
            message = label + "\nПолучено: " + (received / 1024) +
                " КБ\nПопытка: " + attempt + "/4\n" + state;
        }
        display.callSerially(new Runnable() {
            public void run() {
                if (downloadStatus != null) downloadStatus.setText(message);
                if (downloadGauge != null) {
                    downloadGauge.setValue(Gauge.CONTINUOUS_RUNNING);
                }
            }
        });
    }

    private byte[] downloadBytesWithRetry(String url, String label) throws Exception {
        ByteArrayOutputStream data = new ByteArrayOutputStream();
        int attempt = 0;
        long expectedTotal = -1;
        while (attempt < 4) {
            attempt++;
            HttpConnection con = null;
            InputStream in = null;
            long receivedThisAttempt = 0;
            long expectedThisAttempt = -1;
            try {
                con = (HttpConnection)Connector.open(url);
                con.setRequestMethod(HttpConnection.GET);
                con.setRequestProperty("User-Agent", "VK4ME-NEXT/0.4");
                if (data.size() > 0) {
                    con.setRequestProperty("Range", "bytes=" + data.size() + "-");
                }
                int status = con.getResponseCode();
                if (status == HttpConnection.HTTP_PARTIAL) {
                    expectedThisAttempt = con.getLength();
                    if (expectedThisAttempt >= 0) expectedTotal = data.size() + expectedThisAttempt;
                } else if (status == HttpConnection.HTTP_OK) {
                    if (data.size() > 0) data.reset();
                    expectedThisAttempt = con.getLength();
                    expectedTotal = expectedThisAttempt;
                } else {
                    throw new IOException("HTTP " + status);
                }
                in = con.openInputStream();
                byte[] buffer = new byte[1024];
                int count;
                updateDownloadProgress(label, data.size(), expectedTotal, attempt, "Загрузка...");
                while ((count = in.read(buffer)) != -1) {
                    data.write(buffer, 0, count);
                    receivedThisAttempt += count;
                    updateDownloadProgress(label, data.size(), expectedTotal, attempt, "Загрузка...");
                }
                if (expectedThisAttempt >= 0 && receivedThisAttempt < expectedThisAttempt) {
                    throw new IOException("Соединение оборвалось: получено " +
                        receivedThisAttempt + " из " + expectedThisAttempt + " байт");
                }
                if (data.size() == 0) throw new IOException("Сервер вернул пустой файл");
                totalTrafficBytes += receivedThisAttempt;
                pushStatValue(recentTraffic, (int)Math.min(2147483647L, receivedThisAttempt / 1024L));
                updateDownloadProgress(label, data.size(), expectedTotal, attempt, "Загрузка завершена");
                return data.toByteArray();
            } catch (Exception e) {
                if (attempt >= 4) throw e;
                updateDownloadProgress(label, data.size(), expectedTotal, attempt,
                    "Связь прервана. Продолжаю загрузку...");
                try { Thread.sleep(1200L * attempt); } catch (InterruptedException ignored) { }
            } finally {
                try { if (in != null) in.close(); } catch (Exception ignored) { }
                try { if (con != null) con.close(); } catch (Exception ignored) { }
            }
        }
        throw new IOException("Не удалось завершить загрузку");
    }

    private void showMenu() {
        menu = new List(
            "VK4ME NEXT 2.0",
            Choice.IMPLICIT);

        for (int i = 0; i < ITEMS.length; i++) {
            menu.append(ITEMS[i], null);
        }

        menu.setSelectCommand(openCommand);
        menu.addCommand(exitCommand);
        menu.setCommandListener(this);
        menuCanvas = new VKMenuCanvas();
        display.setCurrent(menuCanvas);
    }

    public void commandAction(
            Command c, Displayable s) {

        if (s == videoDirectCanvas) {
            if (c == videoPauseCommand) {
                if (!videoPaused) toggleVideoPause();
            } else if (c == videoResumeCommand) {
                if (videoPaused) toggleVideoPause();
            } else if (c == videoExternalCommand) {
                String externalUrl = currentVideoStreamUrl;
                closeVideoPlayer();
                openVideoInCorePlayer(externalUrl);
            } else if (c == videoStopCommand || c.getCommandType() == Command.BACK) {
                closeVideoPlayer();
                if (videoList != null) display.setCurrent(videoList);
                else showMenu();
            }
            return;
        }

        if (s == photoViewerCanvas) {
            if (c == photoNextCommand) photoViewerCanvas.move(1);
            else if (c == photoPreviousCommand) photoViewerCanvas.move(-1);
            else if (c == photoBackCommand) display.setCurrent(newsForm);
            return;
        }

        if (c == drawerCommand) {
            if (menuCanvas != null) {
                display.setCurrent(menuCanvas);
                menuCanvas.openDrawer();
            }
            return;
        }

        if (c == exitCommand) {
            destroyApp(true);
            notifyDestroyed();
            return;
        }

        if (s == loginForm && c == saveCommand) {
            token = tokenField.getString().trim();

            if (token.length() == 0) {
                showText("Введи токен доступа.");
                return;
            }

            if (saveToken(token)) {
                showMenu();
                openNewsFeedFromCache();
            } else {
                showText("Ошибка сохранения токена.");
            }
            return;
        }

        if (s == menu && c == openCommand) {
            int index = menu.getSelectedIndex();
            if (index == 0) {
                newsNextFrom = "";
                openNewsFeedFromCache();
            } else if (index == 1) {
                request("messages.getConversations?count=30&extended=1");
            } else if (index == 2) {
                request("messages.getConversations?filter=unread&count=30&extended=1");
            } else if (index == 3) {
                showPeerForm(false);
            } else if (index == 4) {
                showPeerForm(true);
            } else if (index == 5) {
                pageOffset = 0; pagedMethod = "friends.get?count=50&fields=first_name,last_name,city,online";
                request(pagedMethod + "&offset=0");
            } else if (index == 6) {
                showSearchForm();
            } else if (index == 7) {
                ownProfileView = true;
                request("users.get?fields=photo_max_orig,photo_400_orig,photo_max,photo_200_orig,photo_200,photo_100,city,status,bdate,online,online_mobile,last_seen,domain,home_town,site,about,activities,interests,books,movies,music,relation,followers_count,counters,can_write_private_message,is_closed,verified");
            } else if (index == 8) {
                pageOffset = 0;
                pagedMethod = "photos.get?album_id=profile&count=20&photo_sizes=1";
                requestPhotos();
            } else if (index == 9) {
                request("groups.get?extended=1&count=30&fields=members_count,description,activity,verified");
            } else if (index == 10) {
                request("notifications.get?count=20");
            } else if (index == 11) {
                showGroupSearchForm();
            } else if (index == 12) {
                requestMusicLibrary();
            } else if (index == 13) {
                showVoiceForm();
            } else if (index == 14) {
                showSettings();
            } else if (index == 15) {
                showStatistics();
            } else if (index == 16) {
                request("video.get?count=30&extended=1");
            } else {
                destroyApp(true);
                notifyDestroyed();
            }
            return;
        }

        if (s == musicList) {
            if (c == musicLibraryPlayCommand) {
                playSelectedMusicTrack(); return;
            }
            if (c == musicRefreshCommand) {
                requestMusicLibrary(); return;
            }
            if (c == musicLinkCommand) {
                showMusicForm(); return;
            }
            if (c.getCommandType() == Command.BACK) { showMenu(); return; }
        }
        if (s == musicForm) {
            if (c == musicPreviousCommand) { playPreviousMusicTrack(); return; }
            if (c == musicNextCommand) { playNextMusicTrack(); return; }
            if (c == musicPlayCommand) {
                String url = musicUrlField.getString().trim();
                if (url.length() == 0 || !(url.startsWith("http://") || url.startsWith("https://"))) musicStatus.setText("Укажи прямую HTTP/HTTPS-ссылку на аудиофайл.");
                else playMusicStream(url);
                return;
            }
            if (c == musicPauseCommand) {
                if (musicPlayer == null) {
                    musicStatus.setText("Сначала выбери трек");
                } else if (!musicPaused) {
                    try {
                        musicResumePosition = musicPlayer.getMediaTime();
                        musicPlayer.stop();
                        musicPaused = true;
                        musicStatus.setText("Пауза");
                    } catch (Exception e) {
                        musicStatus.setText("Не удалось поставить на паузу: " + e.toString());
                    }
                } else {
                    try {
                        if (musicResumePosition >= 0) musicPlayer.setMediaTime(musicResumePosition);
                        musicPlayer.start();
                        musicPaused = false;
                        musicStatus.setText("Воспроизведение");
                    } catch (Exception e) {
                        musicStatus.setText("Не удалось продолжить: " + e.toString());
                    }
                }
                return;
            }
            if (c == musicStopCommand || c.getCommandType() == Command.BACK) {
                if (c == musicStopCommand) { closeMusicPlayer(); musicStatus.setText("Остановлено"); updateMusicProgress(0, musicDurationMicros); }
                else showMenu();
                return;
            }
        }
        if (s == videoList && c == openVideoCommand) {
            int selected = videoList.getSelectedIndex();
            if (selected >= 0 && selected < videoStreamUrls.size()) {
                currentVideoWebUrl = (String)videoWebUrls.elementAt(selected);
                String stream = (String)videoStreamUrls.elementAt(selected);
                if (stream.length() > 0) openVideoInCorePlayer(stream);
                else showVideoWebFallback(selected);
            }
            return;
        }
        if (s == videoList && c == videoWebCommand) {
            int selected = videoList.getSelectedIndex();
            if (selected >= 0 && selected < videoWebUrls.size()) {
                currentVideoWebUrl = (String)videoWebUrls.elementAt(selected);
                openVideoInBrowser();
            }
            return;
        }
        if (s == videoPlayerForm) {
            if (c == videoPauseCommand) {
                if (!videoPaused) toggleVideoPause();
            } else if (c == videoResumeCommand) {
                if (videoPaused) toggleVideoPause();
            } else if (c == videoExternalCommand) {
                String externalUrl = currentVideoStreamUrl;
                closeVideoPlayer();
                openVideoInCorePlayer(externalUrl);
            } else if (c == videoStopCommand || c.getCommandType() == Command.BACK) {
                closeVideoPlayer();
                if (videoList != null) display.setCurrent(videoList); else showMenu();
            }
            return;
        }
        if (s == groupFeedForm && c == groupNextCommand && !groupRequestInProgress) {
            groupWallOffset += feedPostCount; groupAppendMode = true; groupRequestInProgress = true;
            request("wall.get?owner_id=-" + encode(currentGroupId) + "&count=" + feedPostCount + "&offset=" + groupWallOffset + "&filter=all");
            return;
        }
        if (s == groupFeedForm && c == refreshCommand && !groupRequestInProgress) {
            groupWallOffset = 0; groupAppendMode = false; groupFeedForm = null;
            request("wall.get?owner_id=-" + encode(currentGroupId) + "&count=" + feedPostCount + "&offset=0&filter=all");
            return;
        }
        if (s == groupList && c == openGroupCommand) {
            int selected = groupList.getSelectedIndex();
            if (selected >= 0 && selected < groupIds.size()) {
                String groupId = (String)groupIds.elementAt(selected);
                currentGroupId = groupId;
                groupWallOffset = 0; groupAppendMode = false; groupFeedForm = null;
                request("wall.get?owner_id=-" + encode(groupId) + "&count=" + feedPostCount + "&offset=0&filter=all");
            }
            return;
        }
        if (s == conversationList && c == openConversationCommand) {
            int selected = conversationList.getSelectedIndex();
            if (selected >= 0 && selected < conversationPeerIds.size()) {
                currentDialogPeer = (String)conversationPeerIds.elementAt(selected);
                request("messages.getHistory?peer_id=" + encode(currentDialogPeer) + "&count=30&extended=1");
            }
            return;
        }
        if (s == profileForm && c == avatarOpenCommand && currentAvatarUrl.length() > 0) {
            openAvatar(currentAvatarUrl);
            return;
        }
        if (s == profileForm && c == profileAlbumsCommand) {
            currentAlbumOwnerId = currentProfileId;
            request("photos.getAlbums?owner_id=" + encode(currentProfileId) + "&need_covers=1&photo_sizes=1&count=50");
            return;
        }
        if (s == profileForm && c == addFriendCommand) {
            request("friends.add?user_id=" + encode(currentProfileId));
            return;
        }
        if (s == profileForm && c == profilePhotosCommand) {
            pageOffset = 0;
            pagedMethod = "photos.get?owner_id=" + encode(currentProfileId) + "&album_id=profile&count=20&photo_sizes=1";
            requestPhotos();
            return;
        }
        if (s == albumList && c == openAlbumCommand) {
            int selected = albumList.getSelectedIndex();
            if (selected >= 0 && selected < albumIds.size()) {
                pageOffset = 0;
                pagedMethod = "photos.get?owner_id=" + encode(currentAlbumOwnerId) +
                    "&album_id=" + encode((String)albumIds.elementAt(selected)) +
                    "&count=20&photo_sizes=1";
                requestPhotos();
            }
            return;
        }
        if (s == profileForm && c == createWallPostCommand) {
            showWallPostForm();
            return;
        }
        if (s == profileForm && c == profileWallCommand) {
            request("wall.get?owner_id=" + encode(currentProfileId) + "&count=20&filter=owner");
            return;
        }
        if (s == profileForm && c == profileMessageCommand) {
            showSendForm(currentProfileId);
            return;
        }
        if (s == profileForm && c == profileFriendsCommand) {
            pageOffset = 0;
            pagedMethod = "friends.get?user_id=" + encode(currentProfileId) + "&count=50&fields=first_name,last_name,city,online";
            request(pagedMethod + "&offset=0");
            return;
        }
        if (s == viewer && c == replyCommand) {
            if (currentDialogPeer.length() > 0) showSendForm(currentDialogPeer);
            return;
        }
        if (s == peerForm && c == submitCommand) {
            String peer = peerField.getString().trim();
            if (peer.length() == 0) { showText("Введи ID собеседника."); return; }
            if (peerForm.getTitle().indexOf("диалог") >= 0) {
                request("messages.getHistory?peer_id=" + encode(peer) + "&count=30");
            } else {
                showSendForm(peer);
            }
            return;
        }
        if (s == sendForm && c == submitCommand) {
            String peer = peerField.getString().trim();
            String body = messageField.getString().trim();
            if (body.length() == 0) { showText("Сообщение пустое."); return; }
            if (body.length() > 3500) { showText("Слишком длинное сообщение."); return; }
            int randomId = (int)(System.currentTimeMillis() % 2147483647L);
            sendMessage(peer, body, randomId);
            return;
        }
        if (s == voiceForm && c == recordStartCommand) {
            startVoiceRecording();
            return;
        }
        if (s == voiceForm && c == recordStopCommand) {
            stopAndSendVoiceRecording();
            return;
        }
        if (s == voiceForm && c == voiceCommand) {
            String peer = voicePeerField.getString().trim();
            String filePath = voicePathField.getString().trim();
            if (peer.length() == 0 || filePath.length() == 0) {
                showText("Укажи ID собеседника и путь к OGG-файлу.");
                return;
            }
            sendVoiceFile(peer, filePath);
            return;
        }
        if (s == searchForm && c == submitCommand) {
            String q = searchField.getString().trim();
            if (q.length() == 0) { showText("Введи имя или фамилию."); return; }
            request("users.search?q=" + encode(q) + "&count=30&fields=city,photo_100");
            return;
        }
        if (s == groupSearchForm && c == submitCommand) {
            String q = groupSearchField.getString().trim();
            if (q.length() == 0) { showText("Введи название сообщества."); return; }
            request("groups.search?q=" + encode(q) + "&count=30");
            return;
        }
        if (s == commentForm && c == submitCommand) {
            String body = commentField.getString().trim();
            if (body.length() == 0) { showText("Комментарий пустой."); return; }
            request("wall.createComment?owner_id=" + encode(currentCommentsOwnerId) +
                "&post_id=" + encode(currentCommentsPostId) + "&message=" + encode(body));
            return;
        }
        if (s == wallPostForm && c == wallPostBackCommand) {
            if (profileForm != null) display.setCurrent(profileForm);
            else showMenu();
            return;
        }
        if (s == wallPostForm && c == submitCommand) {
            String postText = wallPostField.getString().trim();
            if (postText.length() == 0) { showText("Текст записи пустой."); return; }
            if (postText.length() > 3500) { showText("Слишком длинная запись."); return; }
            request("wall.post?message=" + encode(postText) + "&publish_date=0");
            return;
        }
        if (s == friendList && c == nextPageCommand && pagedMethod != null) {
            pageOffset += 50;
            request(pagedMethod + "&offset=" + pageOffset);
            return;
        }
        if (s == friendList && c == openUserCommand) {
            ownProfileView = false;
            int selected = friendList.getSelectedIndex();
            if (selected >= 0 && selected < friendIds.size()) {
                request("users.get?user_ids=" + encode((String)friendIds.elementAt(selected)) + "&fields=photo_max_orig,photo_400_orig,photo_max,photo_200_orig,photo_200,photo_100,city,status,bdate,online,online_mobile,last_seen,domain,home_town,site,about,activities,interests,books,movies,music,relation,followers_count,counters,can_write_private_message,is_closed,verified");
            }
            return;
        }
        if (s == userList && c == openUserCommand) {
            ownProfileView = false;
            int selected = userList.getSelectedIndex();
            if (selected >= 0 && selected < userIds.size()) {
                request("users.get?user_ids=" + encode((String)userIds.elementAt(selected)) + "&fields=photo_max_orig,photo_400_orig,photo_max,photo_200_orig,photo_200,photo_100,city,status,bdate,online,online_mobile,last_seen,domain,home_town,site,about,activities,interests,books,movies,music,relation,followers_count,counters,can_write_private_message,is_closed,verified");
            }
            return;
        }
        if (s == albumList && (c.getCommandType() == Command.BACK || "Назад".equals(c.getLabel()))) {
            display.setCurrent(profileForm);
            return;
        }
        if (s == photoList && c == photoLikeCommand) {
            int selected = photoList.getSelectedIndex();
            if (selected >= 0 && selected < photoIds.size() && selected < photoOwnerIds.size()) {
                request("likes.add?type=photo&owner_id=" + encode((String)photoOwnerIds.elementAt(selected)) +
                    "&item_id=" + encode((String)photoIds.elementAt(selected)));
            }
            return;
        }
        if (s == photoList && c == photoOpenCommand) {
            int selected = photoList.getSelectedIndex();
            if (selected >= 0 && selected < photoUrls.size()) {
                openPhoto((String)photoUrls.elementAt(selected));
            }
            return;
        }
        if (s == photoList && c == nextPageCommand && pagedMethod != null) {
            pageOffset += 20;
            requestPhotos();
            return;
        }
        if (s == newsForm && c == newsNextCommand && newsNextFrom.length() > 0) {
            newsAppendMode = true;
            requestNews("newsfeed.get?filters=post&count=" + feedPostCount + "&extended=1&start_from=" + encode(newsNextFrom));
            return;
        }
        if (s == viewer && c == newsNextCommand && newsNextFrom.length() > 0) {
            newsAppendMode = true;
            requestNews("newsfeed.get?filters=post&count=" + feedPostCount + "&extended=1&start_from=" + encode(newsNextFrom));
            return;
        }
        if (s == viewer && c == nextPageCommand && pagedMethod != null) {
            pageOffset += 50;
            request(pagedMethod + "&offset=" + pageOffset);
            return;
        }
        if (s == conversationList && "Обновить".equals(c.getLabel())) {
            request("messages.getConversations?count=30&extended=1");
            return;
        }
        if (s == newsForm && c == refreshCommand && currentMethod != null) {
            newsAppendMode = false;
            newsNextFrom = "";
            requestNews("newsfeed.get?filters=post&count=" + feedPostCount + "&extended=1");
            return;
        }
        if (s == viewer && c == refreshCommand && currentMethod != null) {
            newsAppendMode = false;
            request(currentMethod);
            return;
        }
        if (c == backCommand || c.getCommandType() == Command.BACK) {
            if (s == photoList || s == userList || s == peerForm || s == sendForm || s == searchForm) {
                showMenu();
            } else {
                showMenu();
            }
        }
    }

    private void showConversations(String json) {
        try {
            Hashtable root = VKJson.asObject(VKJson.parse(json));
            Hashtable error = VKJson.getObject(root, "error");
            if (error.size() > 0) { showText(VKFormatter.format("messages.getConversations", json)); return; }
            Hashtable response = VKJson.getObject(root, "response");
            Vector items = VKJson.getArray(response, "items");
            conversationPeerIds.removeAllElements();
            conversationList = new List("Сообщения VK", Choice.IMPLICIT);
            for (int i = 0; i < items.size(); i++) {
                Hashtable item = VKJson.asObject(items.elementAt(i));
                Hashtable conversation = VKJson.getObject(item, "conversation");
                Hashtable peer = VKJson.getObject(conversation, "peer");
                String peerId = VKJson.getString(peer, "id");
                if (peerId.length() == 0) continue;
                Hashtable last = VKJson.getObject(item, "last_message");
                String title = VKJson.getString(last, "text");
                if (title.length() == 0) title = "Вложение или пустое сообщение";
                title = limitFeedText(title.replace('\n', ' '), 48);
                String unread = VKJson.getString(conversation, "unread_count");
                if (unread.length() > 0 && !"0".equals(unread)) title = "[" + unread + "] " + title;
                conversationPeerIds.addElement(peerId);
                conversationList.append("ID " + peerId + ": " + title, null);
            }
            if (conversationPeerIds.size() == 0) { showText("Диалогов нет или VK не вернул список.\n\n" + VKFormatter.format("messages.getConversations", json)); return; }
            conversationList.setSelectCommand(openConversationCommand);
            conversationList.addCommand(new Command("Обновить", Command.SCREEN, 2));
            conversationList.addCommand(new Command("Назад", Command.BACK, 3));
            conversationList.setCommandListener(this);
            display.setCurrent(conversationList);
        } catch (Exception e) { showText("Ошибка списка диалогов: " + e.toString()); }
    }

    private String formatMessageHistory(String json) {
        try {
            Hashtable root = VKJson.asObject(VKJson.parse(json));
            Hashtable error = VKJson.getObject(root, "error");
            if (error.size() > 0) return VKFormatter.format("messages.getHistory", json);
            Hashtable response = VKJson.getObject(root, "response");
            Vector items = VKJson.getArray(response, "items");
            StringBuffer out = new StringBuffer();
            out.append("ДИАЛОГ ID ").append(currentDialogPeer).append("\n\n");
            for (int i = items.size() - 1; i >= 0; i--) {
                Hashtable msg = VKJson.asObject(items.elementAt(i));
                String from = VKJson.getString(msg, "from_id");
                String body = VKJson.getString(msg, "text");
                String date = VKJson.getString(msg, "date");
                out.append(from.equals(currentDialogPeer) ? "Собеседник" : "Вы");
                if (date.length() > 0) out.append(" · ").append(date);
                out.append("\n");
                out.append(body.length() == 0 ? "[вложение или пустое сообщение]" : body);
                out.append("\n--------------------\n");
            }
            if (items.size() == 0) out.append("Сообщений пока нет.");
            return limitFeedText(out.toString(), 11500);
        } catch (Exception e) { return "Ошибка чтения диалога: " + e.toString(); }
    }

    private void showVideoResults(String json) {
        try {
            Hashtable root = VKJson.asObject(VKJson.parse(json));
            Hashtable error = VKJson.getObject(root, "error");
            if (error.size() > 0) {
                showText(VKFormatter.format("video.get", json));
                return;
            }
            Hashtable response = VKJson.getObject(root, "response");
            Vector items = VKJson.getArray(response, "items");
            videoStreamUrls.removeAllElements();
            videoWebUrls.removeAllElements();
            videoTitles.removeAllElements();
            videoList = new List("Видео VK", Choice.IMPLICIT);
            for (int i = 0; i < items.size(); i++) {
                Hashtable video = VKJson.asObject(items.elementAt(i));
                String title = VKJson.getString(video, "title");
                String duration = VKJson.getString(video, "duration");
                String owner = VKJson.getString(video, "owner_id");
                String id = VKJson.getString(video, "id");
                if (title.length() == 0) title = "Видеозапись " + (i + 1);
                String row = title;
                if (duration.length() > 0) row += " [" + formatVideoDuration(duration) + "]";
                Hashtable files = VKJson.getObject(video, "files");
                String stream = chooseNokiaVideoStream(files);
                String quality = getNokiaVideoQuality(files);
                if (quality.length() > 0) row += " [" + quality + "p]";

                String web = VKJson.getString(video, "player");
                if (web.length() == 0 && owner.length() > 0 && id.length() > 0)
                    web = "https://vk.com/video" + owner + "_" + id;
                videoStreamUrls.addElement(stream);
                videoWebUrls.addElement(web);
                videoTitles.addElement(title);
                videoList.append(limitFeedText(row, 90), null);
            }
            if (items.size() == 0) {
                showText("VK не вернул видеозаписи.\n\nПроверь доступ к видео и разрешения токена.");
                return;
            }
            videoList.setSelectCommand(openVideoCommand);
            videoList.addCommand(videoWebCommand);
            videoList.addCommand(new Command("Назад", Command.BACK, 3));
            videoList.setCommandListener(this);
            display.setCurrent(videoList);
        } catch (Exception e) {
            showText("Ошибка списка видео: " + e.toString());
        }
    }

    private String chooseNokiaVideoStream(Hashtable files) {
        String stream = VKJson.getString(files, "mp4_240");
        if (stream.length() == 0) stream = VKJson.getString(files, "mp4_144");
        if (stream.length() == 0) stream = VKJson.getString(files, "mp4_360");
        if (stream.length() == 0) stream = VKJson.getString(files, "mp4_480");
        if (stream.length() == 0) stream = VKJson.getString(files, "mp4_720");
        if (stream.length() == 0) stream = VKJson.getString(files, "mp4_1080");
        return stream;
    }

    private String getNokiaVideoQuality(Hashtable files) {
        if (VKJson.getString(files, "mp4_240").length() > 0) return "240";
        if (VKJson.getString(files, "mp4_144").length() > 0) return "144";
        if (VKJson.getString(files, "mp4_360").length() > 0) return "360";
        if (VKJson.getString(files, "mp4_480").length() > 0) return "480";
        if (VKJson.getString(files, "mp4_720").length() > 0) return "720";
        if (VKJson.getString(files, "mp4_1080").length() > 0) return "1080";
        return "";
    }

    private String formatVideoDuration(String value) {
        try {
            int seconds = Integer.parseInt(value);
            int minutes = seconds / 60;
            int rest = seconds % 60;
            return minutes + ":" + (rest < 10 ? "0" : "") + rest;
        } catch (Exception e) {
            return value;
        }
    }

    private void showVideoWebFallback(int index) {
        String title = (String)videoTitles.elementAt(index);
        showText("Видеозапись: " + title +
            "\n\nVK не предоставил прямой MP4-поток через API. " +
            "Попробуй открыть страницу видеозаписи в браузере кнопкой «Открыть в браузере».");
    }

    private class VideoOutputCanvas extends Canvas {
        protected void paint(Graphics g) {
            g.setColor(0x000000);
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(0xFFFFFF);
            g.drawString("VK4ME VIDEO", 4, 4, Graphics.TOP | Graphics.LEFT);
            g.drawString(videoPaused ? "5 — продолжить   0 — назад" :
                "5 — пауза   0 — назад", 4, getHeight() - 4,
                Graphics.BOTTOM | Graphics.LEFT);
        }
        protected void keyPressed(int keyCode) {
            int action = getGameAction(keyCode);
            if (keyCode == KEY_NUM5 || action == FIRE) {
                toggleVideoPause();
            } else if (keyCode == KEY_NUM0 || keyCode == -7) {
                closeVideoPlayer();
                if (videoList != null) display.setCurrent(videoList);
                else showMenu();
            }
        }
    }

    private void toggleVideoPause() {
        try {
            if (videoPlayer == null) return;
            if (videoPaused) {
                videoPlayer.start();
                videoPaused = false;
            } else {
                videoPlayer.stop();
                videoPaused = true;
            }
            if (videoDirectCanvas != null) videoDirectCanvas.repaint();
        } catch (Exception e) {
            showText("Не удалось изменить состояние видео: " + e.toString());
        }
    }

    private class VideoEventHandler implements PlayerListener {
        public void playerUpdate(final Player source, final String event, Object data) {
            if (source != videoPlayer) return;
            if (PlayerListener.END_OF_MEDIA.equals(event)) {
                display.callSerially(new Runnable() {
                    public void run() {
                        if (source == videoPlayer) {
                            closeVideoPlayer();
                            showText("Воспроизведение завершено.");
                        }
                    }
                });
            } else if (PlayerListener.ERROR.equals(event)) {
                final String message = data == null ? "Неизвестная ошибка MMAPI" : data.toString();
                display.callSerially(new Runnable() {
                    public void run() {
                        if (source == videoPlayer) {
                            closeVideoPlayer();
                            showText("Ошибка видеодвижка: " + message);
                        }
                    }
                });
            }
        }
    }

    private void prepareVideoPlayer(Player player) throws Exception {
        player.realize();
        player.prefetch();
        player.addPlayerListener(new VideoEventHandler());
    }



    private void requestMusicLibrary() {
        request("audio.get?count=30&offset=0");
    }

    private void showMusicResults(String json) {
        try {
            Hashtable root = VKJson.asObject(VKJson.parse(json));
            Hashtable error = VKJson.getObject(root, "error");
            if (error.size() > 0) {
                String message = VKJson.getString(error, "error_msg");
                int code = 0;
                try { code = Integer.parseInt(VKJson.getString(error, "error_code")); } catch (Exception ignored) { }
                showText("VK не разрешил получить список музыки.\n" +
                    (message.length() > 0 ? message : "Метод audio.get недоступен для этого токена.") +
                    "\n\nДля списка музыки VK должен разрешить аудио-доступ этому токену. Приложение не обходит это ограничение.");
                return;
            }
            Hashtable response = VKJson.getObject(root, "response");
            Vector tracks = VKJson.getArray(response, "items");
            if (tracks.size() == 0) tracks = VKJson.getArray(root, "response");
            musicTrackLabels.removeAllElements();
            musicTrackUrls.removeAllElements();
            musicTrackRefs.removeAllElements();
            musicList = new List("Моя музыка VK", Choice.IMPLICIT);
            for (int i = 0; i < tracks.size() && i < 30; i++) {
                Hashtable track = VKJson.asObject(tracks.elementAt(i));
                String artist = VKJson.getString(track, "artist");
                String title = VKJson.getString(track, "title");
                String owner = VKJson.getString(track, "owner_id");
                String id = VKJson.getString(track, "id");
                String duration = VKJson.getString(track, "duration");
                String label = (artist.length() > 0 ? artist : "Неизвестный исполнитель") +
                    " — " + (title.length() > 0 ? title : "Аудиозапись");
                String row = label;
                if (duration.length() > 0) row += " [" + formatVideoDuration(duration) + "]";
                String url = VKJson.getString(track, "url");
                String ref = owner.length() > 0 && id.length() > 0 ? owner + "_" + id : "";
                row += url.length() > 0 ? "  ▶" : "  (проверить доступ)";
                musicTrackLabels.addElement(label);
                musicTrackUrls.addElement(url);
                musicTrackRefs.addElement(ref);
                musicList.append(limitFeedText(row, 90), null);
            }
            if (musicTrackLabels.size() == 0) {
                showText("Список музыки пуст или VK не вернул доступные аудиозаписи.");
                return;
            }
            musicList.setSelectCommand(musicLibraryPlayCommand);
            musicList.addCommand(musicRefreshCommand);
            musicList.addCommand(musicLinkCommand);
            musicList.addCommand(new Command("Назад", Command.BACK, 4));
            musicList.setCommandListener(this);
            display.setCurrent(musicList);
        } catch (Exception e) {
            showText("Не удалось разобрать список музыки: " + e.toString());
        }
    }

    private void showMusicForm() {
        if (musicForm == null) {
            musicForm = new Form("VK4ME — Музыка");
            appendVKHeader(musicForm, "Музыкальный плеер");
            musicTrackName = new StringItem("Сейчас играет", "Трек не выбран");
            musicForm.append(musicTrackName);
            musicTimeLabel = new StringItem("Время", "00:00 / --:--");
            musicForm.append(musicTimeLabel);
            musicProgressGauge = new Gauge("Дорожка", true, 1000, 0);
            musicForm.append(musicProgressGauge);
            musicStatus = new StringItem("Статус", "Ожидание");
            musicForm.append(musicStatus);
            musicUrlField = new TextField("Прямая ссылка (если нужна):", "", 1000, TextField.URL);
            musicForm.append(musicUrlField);
            musicPlayCommand = new Command("Воспроизвести", Command.OK, 1);
            musicPreviousCommand = new Command("Предыдущий", Command.SCREEN, 2);
            musicPauseCommand = new Command("Пауза / продолжить", Command.SCREEN, 3);
            musicNextCommand = new Command("Следующий", Command.SCREEN, 4);
            musicStopCommand = new Command("Стоп", Command.STOP, 5);
            musicForm.addCommand(musicPlayCommand);
            musicForm.addCommand(musicPreviousCommand);
            musicForm.addCommand(musicPauseCommand);
            musicForm.addCommand(musicNextCommand);
            musicForm.addCommand(musicStopCommand);
            musicForm.addCommand(new Command("Назад", Command.BACK, 6));
            musicForm.setCommandListener(this);
            musicForm.setItemStateListener(this);
        }
        display.setCurrent(musicForm);
    }

    private void playMusicStream(final String url) {
        if (url == null || url.length() == 0) return;
        stopMusicProgressUpdater();
        try { if (musicPlayer != null) { musicPlayer.stop(); musicPlayer.close(); } } catch (Exception ignored) { }
        musicPlayer = null;
        musicPaused = false;
        musicResumePosition = -1;
        musicDurationMicros = -1;
        musicAdvancePending = false;
        if (musicStatus != null) musicStatus.setText("Подключение к аудио...");
        if (musicProgressGauge != null) musicProgressGauge.setValue(0);
        if (musicTimeLabel != null) musicTimeLabel.setText("00:00 / --:--");
        Thread worker = new Thread(new Runnable() {
            public void run() {
                try {
                    final Player player = Manager.createPlayer(url);
                    player.realize();
                    player.prefetch();
                    long duration = player.getDuration();
                    player.start();
                    musicPlayer = player;
                    musicDurationMicros = duration > 0 ? duration : -1;
                    musicPaused = false;
                    display.callSerially(new Runnable() {
                        public void run() {
                            if (musicStatus != null) musicStatus.setText("Воспроизводится");
                            if (musicForm != null) display.setCurrent(musicForm);
                            startMusicProgressUpdater();
                        }
                    });
                } catch (final Exception e) {
                    display.callSerially(new Runnable() {
                        public void run() {
                            if (musicStatus != null) musicStatus.setText("Ошибка: " + e.toString());
                        }
                    });
                }
            }
        });
        worker.start();
    }

    private void startMusicProgressUpdater() {
        stopMusicProgressUpdater();
        musicProgressRunning = true;
        musicProgressThread = new Thread(new Runnable() {
            public void run() {
                while (musicProgressRunning) {
                    final Player active = musicPlayer;
                    if (active != null && !musicPaused) {
                        try {
                            final long position = active.getMediaTime();
                            final long duration = active.getDuration();
                            if (duration > 0) musicDurationMicros = duration;
                            display.callSerially(new Runnable() {
                                public void run() { updateMusicProgress(position, musicDurationMicros); }
                            });
                            if (duration > 0 && position >= duration - 700000L && musicCurrentIndex >= 0 && !musicAdvancePending) {
                                musicAdvancePending = true;
                                display.callSerially(new Runnable() {
                                    public void run() { playNextMusicTrack(); }
                                });
                            }
                        } catch (Exception ignored) { }
                    }
                    try { Thread.sleep(1000L); } catch (InterruptedException ignored) { }
                }
            }
        });
        musicProgressThread.start();
    }

    private void stopMusicProgressUpdater() {
        musicProgressRunning = false;
        musicProgressThread = null;
    }

    private void updateMusicProgress(long position, long duration) {
        if (position < 0) position = 0;
        if (duration > 0) {
            int value = (int)((position * 1000L) / duration);
            if (value < 0) value = 0;
            if (value > 1000) value = 1000;
            if (musicProgressGauge != null) musicProgressGauge.setValue(value);
            if (musicTimeLabel != null) musicTimeLabel.setText(formatMusicTime(position) + " / " + formatMusicTime(duration));
        } else {
            if (musicProgressGauge != null) musicProgressGauge.setValue(0);
            if (musicTimeLabel != null) musicTimeLabel.setText(formatMusicTime(position) + " / --:--");
        }
    }

    private String formatMusicTime(long micros) {
        if (micros < 0) micros = 0;
        long seconds = micros / 1000000L;
        long minutes = seconds / 60L;
        seconds = seconds % 60L;
        String sec = seconds < 10 ? "0" + seconds : String.valueOf(seconds);
        return minutes + ":" + sec;
    }

    public void itemStateChanged(Item item) {
        if (item == musicProgressGauge && musicPlayer != null && musicDurationMicros > 0) {
            try {
                long target = (musicDurationMicros * (long)musicProgressGauge.getValue()) / 1000L;
                musicPlayer.setMediaTime(target);
                musicResumePosition = target;
                if (musicTimeLabel != null) musicTimeLabel.setText(formatMusicTime(target) + " / " + formatMusicTime(musicDurationMicros));
            } catch (Exception e) {
                if (musicStatus != null) musicStatus.setText("Перемотка недоступна для этого потока.");
            }
        }
    }

    private void playSelectedMusicTrack() {
        if (musicList == null) return;
        playMusicTrackAt(musicList.getSelectedIndex());
    }

    private void playMusicTrackAt(final int index) {
        if (index < 0 || index >= musicTrackLabels.size()) return;
        musicCurrentIndex = index;
        final String label = (String)musicTrackLabels.elementAt(index);
        String url = (String)musicTrackUrls.elementAt(index);
        showMusicForm();
        if (musicTrackName != null) musicTrackName.setText(label);
        if (musicStatus != null) musicStatus.setText("Подготовка трека...");
        if (url.length() > 0) {
            musicUrlField.setString(url);
            playMusicStream(url);
            return;
        }
        final String ref = (String)musicTrackRefs.elementAt(index);
        Thread worker = new Thread(new Runnable() {
            public void run() {
                final String resolved = resolveFeedAudioUrl(ref);
                display.callSerially(new Runnable() {
                    public void run() {
                        if (resolved.length() > 0) {
                            musicUrlField.setString(resolved);
                            playMusicStream(resolved);
                        } else {
                            if (musicStatus != null) musicStatus.setText("VK не предоставил прямой аудиопоток для этой записи.");
                        }
                    }
                });
            }
        });
        worker.start();
    }

    private void playNextMusicTrack() {
        if (musicCurrentIndex >= 0 && musicCurrentIndex + 1 < musicTrackLabels.size()) playMusicTrackAt(musicCurrentIndex + 1);
        else {
            musicAdvancePending = false;
            if (musicStatus != null) musicStatus.setText("Конец списка");
        }
    }

    private void playPreviousMusicTrack() {
        if (musicCurrentIndex > 0) playMusicTrackAt(musicCurrentIndex - 1);
        else if (musicCurrentIndex == 0) playMusicTrackAt(0);
    }

    private void closeMusicPlayer() {
        stopMusicProgressUpdater();
        try { if (musicPlayer != null) { musicPlayer.stop(); musicPlayer.close(); } } catch (Exception ignored) { }
        musicPlayer = null;
        musicPaused = false;
        musicResumePosition = -1;
        musicDurationMicros = -1;
        musicAdvancePending = false;
    }

    private void openVideoInCorePlayer(String streamUrl) {
        if (streamUrl == null || streamUrl.length() == 0) {
            showText("Прямая ссылка на видео отсутствует.");
            return;
        }
        try {
            // Hand the direct stream URL to Symbian's registered external handler.
            // CorePlayer must be installed and associated with the video URL/file type.
            platformRequest(streamUrl);
        } catch (Exception e) {
            showText("Не удалось передать видео внешнему проигрывателю. Проверь, установлен ли CorePlayer и назначен ли он для MP4.\\n\\n" + e.toString());
        }
    }

    private void playVideoStream(final String streamUrl) {
        closeVideoPlayer();
        currentVideoStreamUrl = streamUrl;
        videoPaused = false;
        showText("Подготавливаю видеопоток для Nokia...");
        Thread worker = new Thread(new Runnable() {
            public void run() {
                Player player = null;
                Exception directError = null;
                try {
                    player = Manager.createPlayer(streamUrl);
                    player.realize();
                    Control control = player.getControl("VideoControl");
                    if (!(control instanceof VideoControl)) {
                        throw new Exception("Поток не предоставляет VideoControl.");
                    }
                    final Player directPlayer = player;
                    final VideoControl directControl = (VideoControl)control;
                    final VideoOutputCanvas canvas = new VideoOutputCanvas();
                    canvas.setFullScreenMode(true);
                    canvas.addCommand(videoPauseCommand);
                    canvas.addCommand(videoResumeCommand);
                    canvas.addCommand(videoExternalCommand);
                    canvas.addCommand(videoStopCommand);
                    canvas.addCommand(new Command("Назад", Command.BACK, 2));
                    canvas.setCommandListener(VK4MENext.this);
                    directControl.initDisplayMode(VideoControl.USE_DIRECT_VIDEO, canvas);
                    int sw = directControl.getSourceWidth();
                    int sh = directControl.getSourceHeight();
                    if (sw > 0 && sh > 0) {
                        int vw = canvas.getWidth();
                        int vh = canvas.getHeight();
                        if (vw < 1) vw = 220;
                        if (vh < 1) vh = 280;
                        int dw = vw;
                        int dh = (sh * dw) / sw;
                        if (dh > vh) {
                            dh = vh;
                            dw = (sw * dh) / sh;
                        }
                        if (dw < 1) dw = 1;
                        if (dh < 1) dh = 1;
                        directControl.setDisplayLocation((vw - dw) / 2, (vh - dh) / 2);
                        directControl.setDisplaySize(dw, dh);
                    }
                    directPlayer.prefetch();
                    directPlayer.addPlayerListener(new VideoEventHandler());
                    display.callSerially(new Runnable() {
                        public void run() {
                            try {
                                videoPlayer = directPlayer;
                                videoControl = directControl;
                                videoDirectCanvas = canvas;
                                videoPlayerForm = null;
                                directControl.setVisible(true);
                                display.setCurrent(canvas);
                                directPlayer.start();
                            } catch (Exception e) {
                                try { directPlayer.close(); } catch (Exception ignored) { }
                                showText("Не удалось запустить прямой видеовывод: " + e.toString());
                            }
                        }
                    });
                    return;
                } catch (Exception e) {
                    directError = e;
                    if (player != null) {
                        try { player.close(); } catch (Exception ignored) { }
                    }
                }

                // Re-create Player: MMAPI forbids initializing a second display mode
                // after the first one was successfully selected.
                Player fallback = null;
                try {
                    fallback = Manager.createPlayer(streamUrl);
                    fallback.realize();
                    Control control = fallback.getControl("VideoControl");
                    if (!(control instanceof VideoControl)) {
                        throw new Exception("Видеоконтрол недоступен и в резервном режиме.");
                    }
                    final Player guiPlayer = fallback;
                    final VideoControl guiControl = (VideoControl)control;
                    Object primitive = guiControl.initDisplayMode(VideoControl.USE_GUI_PRIMITIVE, null);
                    if (!(primitive instanceof Item)) {
                        throw new Exception("Телефон не вернул LCDUI Item для видеовывода.");
                    }
                    final Item videoItem = (Item)primitive;
                    int width = guiControl.getSourceWidth();
                    int height = guiControl.getSourceHeight();
                    if (width > 0 && height > 0) {
                        int targetWidth = 220;
                        int targetHeight = (height * targetWidth) / width;
                        if (targetHeight > 180) {
                            targetHeight = 180;
                            targetWidth = (width * targetHeight) / height;
                        }
                        if (targetWidth < 1) targetWidth = 1;
                        if (targetHeight < 1) targetHeight = 1;
                        guiControl.setDisplaySize(targetWidth, targetHeight);
                        videoItem.setPreferredSize(targetWidth, targetHeight);
                    }
                    fallback.prefetch();
                    fallback.addPlayerListener(new VideoEventHandler());
                    display.callSerially(new Runnable() {
                        public void run() {
                            try {
                                videoPlayer = guiPlayer;
                                videoControl = guiControl;
                                videoDirectCanvas = null;
                                videoPlayerForm = new Form("Видео VK");
                                videoPlayerForm.append(videoItem);
                                videoPlayerForm.append(new StringItem(null,
                                    "Встроенный видеовывод · Nokia 5730"));
                                videoPlayerForm.addCommand(videoPauseCommand);
                                videoPlayerForm.addCommand(videoResumeCommand);
                                videoPlayerForm.addCommand(videoExternalCommand);
                                videoPlayerForm.addCommand(videoStopCommand);
                                videoPlayerForm.addCommand(new Command("Назад", Command.BACK, 2));
                                videoPlayerForm.setCommandListener(VK4MENext.this);
                                guiControl.setVisible(true);
                                display.setCurrent(videoPlayerForm);
                                guiPlayer.start();
                            } catch (Exception e) {
                                try { guiPlayer.close(); } catch (Exception ignored) { }
                                showText("Ошибка запуска резервного видеовывода: " + e.toString());
                            }
                        }
                    });
                } catch (final Exception fallbackError) {
                    if (fallback != null) {
                        try { fallback.close(); } catch (Exception ignored) { }
                    }
                    final String first = directError == null ? "" : directError.toString();
                    display.callSerially(new Runnable() {
                        public void run() {
                            String types = "";
                            String protocols = "";
                            try {
                                String[] values = Manager.getSupportedContentTypes(null);
                                if (values != null) {
                                    for (int i = 0; i < values.length; i++) {
                                        if (i > 0) types += ", ";
                                        types += values[i];
                                    }
                                }
                            } catch (Exception ignored) { }
                            try {
                                String[] values = Manager.getSupportedProtocols(null);
                                if (values != null) {
                                    for (int i = 0; i < values.length; i++) {
                                        if (i > 0) protocols += ", ";
                                        protocols += values[i];
                                    }
                                }
                            } catch (Exception ignored) { }
                            showText("Встроенный видеоплеер не смог открыть поток.\n\n" +
                                "Прямой вывод: " + first + "\nРезервный вывод: " +
                                fallbackError.toString() +
                                (types.length() > 0 ? "\n\nФорматы телефона: " + types : "") +
                                (protocols.length() > 0 ? "\nПротоколы: " + protocols : "") +
                                "\n\nНужна прямая ссылка на совместимый MP4/3GP поток.");
                        }
                    });
                }
            }
        });
        worker.start();
    }

    private void openVideoInBrowser() {
        if (currentVideoWebUrl == null || currentVideoWebUrl.length() == 0) {
            showText("Ссылка на страницу видео отсутствует.");
            return;
        }
        try {
            platformRequest(currentVideoWebUrl);
        } catch (Exception e) {
            showText("Не удалось открыть браузер: " + e.toString());
        }
    }

    private void closeVideoPlayer() {
        try { if (videoControl != null) videoControl.setVisible(false); } catch (Exception ignored) { }
        try { if (videoPlayer != null) videoPlayer.stop(); } catch (Exception ignored) { }
        try { if (videoPlayer != null) videoPlayer.close(); } catch (Exception ignored) { }
        videoControl = null;
        videoPlayer = null;
        videoPlayerForm = null;
        videoDirectCanvas = null;
        videoPaused = false;
    }

    private void showGroupResults(String json, String method) {
        try {
            Hashtable root = VKJson.asObject(VKJson.parse(json));
            Hashtable error = VKJson.getObject(root, "error");
            if (error.size() > 0) { showText(VKFormatter.format(method, json)); return; }
            Hashtable response = VKJson.getObject(root, "response");
            Vector items = VKJson.getArray(response, "items");
            groupIds.removeAllElements();
            groupList = new List(method.indexOf("groups.search") == 0 ? "Поиск сообществ" : "Мои сообщества", Choice.IMPLICIT);
            for (int i = 0; i < items.size(); i++) {
                Hashtable group = VKJson.asObject(items.elementAt(i));
                String id = VKJson.getString(group, "id");
                if (id.length() == 0) continue;
                String name = VKJson.getString(group, "name");
                String activity = VKJson.getString(group, "activity");
                String members = VKJson.getString(group, "members_count");
                if (name.length() == 0) name = "Сообщество";
                String row = name;
                if (activity.length() > 0) row += " / " + activity;
                if (members.length() > 0) row += " · " + members + " участников";
                groupIds.addElement(id);
                groupList.append(limitFeedText(row, 90), null);
            }
            if (groupIds.size() == 0) { showText("Сообщества не найдены или VK не вернул список.\n\n" + VKFormatter.format(method, json)); return; }
            groupList.setSelectCommand(openGroupCommand);
            groupList.addCommand(new Command("Назад", Command.BACK, 2));
            groupList.setCommandListener(this);
            display.setCurrent(groupList);
        } catch (Exception e) { showText("Ошибка списка сообществ: " + e.toString()); }
    }

    private void showGroupWall(final String json) {
        try {
            Hashtable root = VKJson.asObject(VKJson.parse(json));
            Hashtable error = VKJson.getObject(root, "error");
            if (error.size() > 0) {
                showText(VKFormatter.format(currentMethod, json));
                return;
            }
            Hashtable response = VKJson.getObject(root, "response");
            Vector posts = VKJson.getArray(response, "items");
            final Vector bodies = new Vector();
            final Vector postIds = new Vector();
            final Vector ownerIds = new Vector();
            final Vector photoUrls = new Vector();
            final Vector videoThumbLists = new Vector();
            final Vector videoTargetLists = new Vector();
            final Vector audioLabelLists = new Vector();
            final Vector audioUrlLists = new Vector();
            final Vector audioRefLists = new Vector();
            int limit = posts.size();
            if (limit > 10) limit = 10;
            for (int i = 0; i < limit; i++) {
                Hashtable post = VKJson.asObject(posts.elementAt(i));
                postIds.addElement(VKJson.getString(post, "id"));
                String groupOwner = VKJson.getString(post, "owner_id");
                if (groupOwner.length() == 0) groupOwner = "-" + currentGroupId;
                ownerIds.addElement(groupOwner);
                StringBuffer body = new StringBuffer();
                body.append("СООБЩЕСТВО  •  ПУБЛИКАЦИЯ").append("\n");
                String date = VKJson.getString(post, "date");
                if (date.length() > 0) body.append(date).append("\n");
                body.append("--------------------------------").append("\n");
                String text = VKJson.getString(post, "text");
                body.append(text.length() == 0 ? "Публикация с вложениями" : text);
                Hashtable likes = VKJson.getObject(post, "likes");
                Hashtable comments = VKJson.getObject(post, "comments");
                Hashtable reposts = VKJson.getObject(post, "reposts");
                body.append("\n\n♥ ").append(VKJson.getString(likes, "count"));
                body.append("   Комментарии: ").append(VKJson.getString(comments, "count"));
                body.append("   Репосты: ").append(VKJson.getString(reposts, "count"));
                bodies.addElement(body.toString());
                Vector urls = new Vector();
                collectFeedPhotoUrls(post, urls, 0);
                photoUrls.addElement(urls);
                Vector vt = new Vector(); Vector vu = new Vector();
                collectFeedVideoData(post, vt, vu, 0);
                videoThumbLists.addElement(vt); videoTargetLists.addElement(vu);
                Vector al = new Vector(); Vector au = new Vector(); Vector ar = new Vector(); collectFeedAudioData(post, al, au, ar, 0);
                audioLabelLists.addElement(al); audioUrlLists.addElement(au); audioRefLists.addElement(ar);
            }
            totalFeedPosts += bodies.size();
            pushStatValue(recentActivity, bodies.size());
            showText(groupAppendMode ? "Загружаю следующие публикации сообщества..." : "Загружаю публикации сообщества...");
            Thread worker = new Thread(new Runnable() {
                public void run() {
                    try {
                        for (int i = 0; i < audioUrlLists.size(); i++) {
                            Vector urls = (Vector)audioUrlLists.elementAt(i);
                            Vector refs = (Vector)audioRefLists.elementAt(i);
                            for (int j = 0; j < urls.size() && j < refs.size(); j++) {
                                if (((String)urls.elementAt(j)).length() == 0) {
                                    String resolved = resolveFeedAudioUrl((String)refs.elementAt(j));
                                    if (resolved.length() > 0) urls.setElementAt(resolved, j);
                                }
                            }
                        }
                        final Vector loadedVideoThumbs = new Vector();
                        for (int i = 0; i < videoThumbLists.size(); i++) {
                            Vector vt = (Vector)videoThumbLists.elementAt(i); Vector vi = new Vector();
                            for (int j = 0; j < vt.size(); j++) { Image im = downloadFeedImage((String)vt.elementAt(j)); if (im != null) vi.addElement(im); }
                            loadedVideoThumbs.addElement(vi);
                        }
                        display.callSerially(new Runnable() {
                            public void run() {
                                Form feed;
                                if (groupAppendMode && groupFeedForm != null) {
                                    feed = groupFeedForm;
                                } else {
                                    feed = new Form("Сообщество VK");
                                    appendVKHeader(feed, "Публикации сообщества");
                                    feedPhotoImages.removeAllElements(); feedVideoThumbImages.removeAllElements(); feedVideoTargetUrls.removeAllElements(); feedAudioItems.removeAllElements(); feedAudioUrls.removeAllElements();
                                    groupFeedForm = feed;
                                }
                                if (groupAppendMode) {
                                    feed.append(new StringItem(null, "↓ Загружена следующая порция публикаций"));
                                }
                                new FeedBatchAppender(feed, bodies, photoUrls,
                                    audioLabelLists, audioUrlLists, loadedVideoThumbs,
                                    videoTargetLists, false, groupAppendMode, postIds, ownerIds).run();
                            }
                        });
                    } catch (Exception e) {
                        groupRequestInProgress = false;
                        final String error = e.toString();
                        display.callSerially(new Runnable() {
                            public void run() { showText("Ошибка загрузки публикаций сообщества: " + error); }
                        });
                    }
                }
            });
            worker.start();
        } catch (Exception e) {
            showText("Ошибка чтения сообщества: " + e.toString());
        }
    }



    private class FeedBatchAppender implements Runnable {
        private Form target;
        private Vector bodies;
        private Vector photos;
        private Vector audioLabels;
        private Vector audioUrls;
        private Vector videoThumbs;
        private Vector videoTargets;
        private boolean newsFeed;
        private boolean appendMode;
        private Vector postIds;
        private Vector ownerIds;
        private int index = 0;

        FeedBatchAppender(Form form, Vector postBodies, Vector postPhotos,
                Vector postAudioLabels, Vector postAudioUrls,
                Vector postVideoThumbs, Vector postVideoTargets,
                boolean isNews, boolean isAppend, Vector ids, Vector owners) {
            target = form; bodies = postBodies; photos = postPhotos;
            audioLabels = postAudioLabels; audioUrls = postAudioUrls;
            videoThumbs = postVideoThumbs; videoTargets = postVideoTargets;
            newsFeed = isNews; appendMode = isAppend;
            postIds = ids; ownerIds = owners;
        }

        public void run() {
            int stop = index + 2;
            if (stop > bodies.size()) stop = bodies.size();
            while (index < stop) {
                target.append(new VKCardItem((String)bodies.elementAt(index), !newsFeed));
                if (index < postIds.size() && index < ownerIds.size()) {
                    StringItem actions = new StringItem(null, "♥ Лайк   ·   Комментарии");
                    actions.addCommand(postLikeCommand);
                    actions.addCommand(postCommentsCommand);
                    actions.setDefaultCommand(postLikeCommand);
                    actions.setItemCommandListener(VK4MENext.this);
                    feedActionItems.addElement(actions);
                    feedActionPostIds.addElement(postIds.elementAt(index));
                    feedActionOwnerIds.addElement(ownerIds.elementAt(index));
                    target.append(actions);
                }
                appendFeedAudio(target, (Vector)audioLabels.elementAt(index),
                    (Vector)audioUrls.elementAt(index));
                Vector photoUrlsForPost = (Vector)photos.elementAt(index);
                for (int j = 0; j < photoUrlsForPost.size() && j < feedPhotoLimit; j++) {
                    target.append(new LazyFeedPhotoItem((String)photoUrlsForPost.elementAt(j)));
                }
                Vector vt = (Vector)videoThumbs.elementAt(index);
                Vector vu = (Vector)videoTargets.elementAt(index);
                for (int j = 0; j < vt.size() && j < vu.size(); j++) {
                    Image im = (Image)vt.elementAt(j);
                    feedVideoThumbImages.addElement(im);
                    feedVideoTargetUrls.addElement((String)vu.elementAt(j));
                    target.append(new StringItem(null, "▶ ВИДЕО"));
                    ImageItem vi = new ImageItem(null, im, ImageItem.LAYOUT_CENTER, "Обложка видео");
                    vi.setDefaultCommand(videoAttachmentOpenCommand);
                    vi.setItemCommandListener(VK4MENext.this);
                    target.append(vi);
                }
                target.append(new StringItem(null, " "));
                index++;
            }
            if (index < bodies.size()) {
                display.callSerially(this);
                return;
            }
            if (bodies.size() == 0) {
                target.append(newsFeed ? "Лента пуста или VK не вернул публикации."
                    : "В сообществе пока нет публикаций.");
            }
            if (newsFeed) {
                newsAppendMode = false;
                target.addCommand(new Command("Назад", Command.BACK, 1));
                target.addCommand(refreshCommand);
                if (newsNextFrom.length() > 0) target.addCommand(newsNextCommand);
                newsRequestInProgress = false;
            } else {
                if (bodies.size() >= feedPostCount) target.addCommand(groupNextCommand);
                if (!appendMode) {
                    target.addCommand(new Command("Назад", Command.BACK, 1));
                    target.addCommand(refreshCommand);
                }
                groupAppendMode = false;
                groupRequestInProgress = false;
            }
            target.setCommandListener(VK4MENext.this);
            if (display.getCurrent() != target) display.setCurrent(target);
        }
    }

    private class LazyFeedPhotoItem extends CustomItem {
        private String imageUrl;
        private Image loadedImage;
        private boolean loading = false;
        private boolean attempted = false;
        private String status = "↓ Фото загрузится при прокрутке сюда";

        LazyFeedPhotoItem(String url) {
            super("Фотография");
            imageUrl = url == null ? "" : url;
            setDefaultCommand(photoOpenCommand);
            setItemCommandListener(VK4MENext.this);
        }

        protected int getMinContentWidth() { return 180; }
        protected int getMinContentHeight() { return 90; }
        protected int getPrefContentWidth(int height) { return 220; }
        protected int getPrefContentHeight(int width) {
            return loadedImage == null ? 90 : Math.max(90, loadedImage.getHeight());
        }

        protected void paint(Graphics g, int width, int height) {
            g.setColor(238, 244, 250);
            g.fillRoundRect(0, 0, width, height, 8, 8);
            if (loadedImage != null) {
                g.drawImage(loadedImage, width / 2, 4, Graphics.TOP | Graphics.HCENTER);
            } else {
                g.setColor(45, 80, 120);
                g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL));
                g.drawString(status, 8, height / 2, Graphics.LEFT | Graphics.BASELINE);
            }
        }

        protected boolean traverse(int direction, int viewportWidth, int viewportHeight, int[] visibleRect) {
            if (!attempted && !loading) loadWhenVisible();
            return false;
        }

        private void loadWhenVisible() {
            attempted = true;
            loading = true;
            status = "Загружаю фотографию...";
            repaint();
            final LazyFeedPhotoItem self = this;
            Thread loader = new Thread(new Runnable() {
                public void run() {
                    final Image image = downloadFeedImage(imageUrl);
                    display.callSerially(new Runnable() {
                        public void run() {
                            loading = false;
                            loadedImage = image;
                            status = image == null ? "Не удалось загрузить фото" : "";
                            repaint();
                            invalidate();
                        }
                    });
                }
            });
            loader.start();
        }

        Image getLoadedImage() { return loadedImage; }
    }

    private void openLazyPhotoViewer(LazyFeedPhotoItem item) {
        Image image = item.getLoadedImage();
        if (image == null) {
            showText("Фотография ещё загружается. Прокрути до неё и подожди немного.");
            return;
        }
        Vector one = new Vector();
        one.addElement(image);
        photoViewerCanvas = new PhotoViewerCanvas(one, 0);
        display.setCurrent(photoViewerCanvas);
    }

    private class ProfileResultCardItem extends CustomItem {
        private String title;
        private String idText;
        private String detail;
        private String presence;
        ProfileResultCardItem(String name, String id, String info, String state) {
            super("Профиль пользователя");
            title = name == null ? "Пользователь VK" : name;
            idText = id == null ? "" : id;
            detail = info == null ? "" : info;
            presence = state == null ? "" : state;
        }
        protected int getMinContentWidth() { return 180; }
        protected int getMinContentHeight() { return 62; }
        protected int getPrefContentWidth(int height) { return 220; }
        protected int getPrefContentHeight(int width) { return 62; }
        protected void paint(Graphics g, int width, int height) {
            g.setColor(themeMode == 2 ? 38 : 255, themeMode == 2 ? 48 : 255, themeMode == 2 ? 62 : 255);
            g.fillRoundRect(0, 0, width, height, 9, 9);
            g.setColor(0, 119, 255);
            g.fillRoundRect(7, 8, 38, 38, 19, 19);
            g.setColor(255,255,255);
            g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
            String initials = title.length() > 0 ? title.substring(0,1).toUpperCase() : "VK";
            g.drawString(initials, 26, 17, Graphics.TOP | Graphics.HCENTER);
            g.setColor(themeMode == 2 ? 245 : 35, themeMode == 2 ? 245 : 50, themeMode == 2 ? 245 : 65);
            g.drawString(fitCardText(title, 22), 53, 7, Graphics.TOP | Graphics.LEFT);
            g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL));
            g.drawString(idText, 53, 27, Graphics.TOP | Graphics.LEFT);
            g.drawString(fitCardText(detail.length() > 0 ? detail : presence, 24), 53, 42, Graphics.TOP | Graphics.LEFT);
        }
        private String fitCardText(String value, int max) {
            if (value == null) return "";
            return value.length() > max ? value.substring(0, max - 1) + "…" : value;
        }
    }

    private class ProfileBannerItem extends CustomItem {
        private String title;
        private String subtitle;
        private String presence;

        ProfileBannerItem(String name, String id, String state) {
            super("Профиль");
            title = name == null ? "" : name;
            subtitle = id == null ? "" : "vk.com/id" + id;
            presence = state == null ? "" : state;
        }

        protected int getMinContentWidth() { return 180; }
        protected int getMinContentHeight() { return 66; }
        protected int getPrefContentWidth(int height) { return 220; }
        protected int getPrefContentHeight(int width) { return 66; }

        protected void paint(Graphics g, int width, int height) {
            g.setColor(0, 119, 255);
            g.fillRoundRect(0, 0, width, height, 10, 10);
            g.setColor(255, 255, 255);
            g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_LARGE));
            String shown = title;
            while (shown.length() > 22) shown = shown.substring(0, shown.length() - 1);
            g.drawString(shown, 10, 8, Graphics.TOP | Graphics.LEFT);
            g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL));
            g.drawString(subtitle, 10, 34, Graphics.TOP | Graphics.LEFT);
            g.drawString(presence, 10, 49, Graphics.TOP | Graphics.LEFT);
        }
    }

    private class ProfileStatsItem extends CustomItem {
        private String[] values;
        private String[] labels;

        ProfileStatsItem(String friends, String photos, String videos, String followers) {
            super("Статистика");
            values = new String[] { safeCount(friends), safeCount(photos), safeCount(videos), safeCount(followers) };
            labels = new String[] { "Друзья", "Фото", "Видео", "Подписчики" };
        }

        private String safeCount(String value) {
            return value == null || value.length() == 0 ? "—" : value;
        }

        protected int getMinContentWidth() { return 180; }
        protected int getMinContentHeight() { return 48; }
        protected int getPrefContentWidth(int height) { return 220; }
        protected int getPrefContentHeight(int width) { return 48; }

        protected void paint(Graphics g, int width, int height) {
            int cell = width / 4;
            g.setColor(232, 241, 252);
            g.fillRoundRect(0, 0, width, height, 8, 8);
            for (int i = 0; i < 4; i++) {
                int center = cell * i + cell / 2;
                g.setColor(0, 90, 190);
                g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
                g.drawString(values[i], center, 5, Graphics.TOP | Graphics.HCENTER);
                g.setColor(70, 85, 105);
                g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL));
                g.drawString(labels[i], center, 27, Graphics.TOP | Graphics.HCENTER);
            }
        }
    }

    private class VKHeaderItem extends CustomItem {
        private String heading;
        private String subheading;
        VKHeaderItem(String title, String subtitle) {
            super("ВКонтакте");
            heading = title == null ? "ВКонтакте" : title;
            subheading = subtitle == null ? "" : subtitle;
        }
        protected int getMinContentWidth() { return 180; }
        protected int getMinContentHeight() { return 42; }
        protected int getPrefContentWidth(int height) { return 220; }
        protected int getPrefContentHeight(int width) { return 42; }
        protected void paint(Graphics g, int width, int height) {
            g.setColor(themeMode == 2 ? 35 : (themeMode == 1 ? 238 : 0),
                themeMode == 2 ? 42 : (themeMode == 1 ? 242 : 119),
                themeMode == 2 ? 54 : (themeMode == 1 ? 246 : 255));
            if (cardStyle == 1) g.fillRect(0,0,width,height);
            else g.fillRoundRect(0,0,width,height,cardStyle == 0 ? 10 : 2,cardStyle == 0 ? 10 : 2);
            setAccentColor(g);
            g.fillRect(0,height-3,width,3);
            g.setColor(themeMode == 1 ? 35 : 255);
            g.setFont(Font.getFont(Font.FACE_SYSTEM,Font.STYLE_BOLD,Font.SIZE_MEDIUM));
            String title = heading;
            while (g.getFont().stringWidth(title) > width - 18 && title.length() > 3) title = title.substring(0,title.length()-1);
            g.drawString(title,9,5,Graphics.TOP|Graphics.LEFT);
            g.setFont(Font.getFont(Font.FACE_SYSTEM,Font.STYLE_PLAIN,Font.SIZE_SMALL));
            g.drawString(subheading,9,24,Graphics.TOP|Graphics.LEFT);
        }
    }

    private class VKCardItem extends CustomItem {
        private String heading = "";
        private String metadata = "";
        private String footer = "";
        private Vector bodyLines = new Vector();
        private boolean communityCard = false;
        private Font bodyFont;
        private Font headerFont;
        private Font metaFont;
        private int lineHeight;

        VKCardItem(String value, boolean community) {
            super("Публикация");
            communityCard = community;
            String text = value == null ? "" : value;
            Vector raw = new Vector();
            int start = 0;
            while (start <= text.length()) {
                int end = text.indexOf('\n', start);
                if (end < 0) end = text.length();
                raw.addElement(text.substring(start, end));
                if (end == text.length()) break;
                start = end + 1;
            }
            if (raw.size() > 0) heading = ((String)raw.elementAt(0)).trim();
            if (raw.size() > 1) metadata = ((String)raw.elementAt(1)).trim();
            for (int i = 2; i < raw.size(); i++) {
                String line = ((String)raw.elementAt(i)).trim();
                if (line.startsWith("---")) continue;
                if (line.startsWith("♥")) { footer = line; continue; }
                bodyLines.addElement(line.length() == 0 ? " " : line);
            }
            bodyFont = Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN,
                textSizeMode == 2 ? Font.SIZE_MEDIUM : Font.SIZE_SMALL);
            headerFont = Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_MEDIUM);
            metaFont = Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL);
            lineHeight = bodyFont.getHeight() + (controlScale == 2 ? 5 : 3);
        }

        protected int getMinContentWidth() { return 180; }
        protected int getMinContentHeight() { return 68; }
        protected int getPrefContentWidth(int height) { return 220; }

        private Vector wrapBody(int availableWidth) {
            Vector wrapped = new Vector();
            for (int i = 0; i < bodyLines.size(); i++) {
                String paragraph = (String)bodyLines.elementAt(i);
                if (" ".equals(paragraph)) { wrapped.addElement(" "); continue; }
                while (bodyFont.stringWidth(paragraph) > availableWidth && paragraph.length() > 1) {
                    int cut = paragraph.length();
                    while (cut > 1 && bodyFont.stringWidth(paragraph.substring(0, cut)) > availableWidth) cut--;
                    int space = paragraph.lastIndexOf(' ', cut);
                    if (space > 1) cut = space;
                    wrapped.addElement(paragraph.substring(0, cut).trim());
                    paragraph = paragraph.substring(cut).trim();
                }
                if (paragraph.length() > 0) wrapped.addElement(paragraph);
            }
            return wrapped;
        }

        private String fit(String value, Font font, int width) {
            if (value == null) return "";
            String result = value;
            while (result.length() > 2 && font.stringWidth(result) > width)
                result = result.substring(0, result.length() - 2) + "…";
            return result;
        }

        protected int getPrefContentHeight(int width) {
            int inner = width - 24;
            if (inner < 80) inner = 80;
            Vector wrapped = wrapBody(inner);
            int h = 12 + headerFont.getHeight() + metaFont.getHeight() + 10;
            h += wrapped.size() * lineHeight;
            if (footer.length() > 0) h += metaFont.getHeight() + 12;
            return h + 12;
        }

        protected void paint(Graphics g, int width, int height) {
            int dark = themeMode == 2 ? 1 : 0;
            int left = controlScale == 0 ? 3 : 5;
            if (dark == 1) g.setColor(35, 42, 54);
            else g.setColor(themeMode == 1 ? 246 : 255, themeMode == 1 ? 248 : 255, themeMode == 1 ? 251 : 255);
            if (cardStyle == 1) g.fillRect(0, 0, width, height);
            else g.fillRoundRect(0, 0, width, height, 12, 12);

            if (communityCard) g.setColor(0, 164, 145);
            else setAccentColor(g);
            g.fillRoundRect(0, 0, 4, height, 4, 4);

            int y = 9;
            g.setFont(headerFont);
            if (dark == 1) g.setColor(238, 242, 248);
            else g.setColor(25, 38, 55);
            g.drawString(fit(heading, headerFont, width - 28), 12, y, Graphics.TOP | Graphics.LEFT);
            y += headerFont.getHeight() + 2;

            g.setFont(metaFont);
            g.setColor(dark == 1 ? 157 : 120, dark == 1 ? 169 : 132, dark == 1 ? 184 : 148);
            g.drawString(fit(metadata, metaFont, width - 28), 12, y, Graphics.TOP | Graphics.LEFT);
            y += metaFont.getHeight() + 6;

            g.setColor(dark == 1 ? 75 : 231, dark == 1 ? 88 : 236, dark == 1 ? 105 : 242);
            g.drawLine(12, y, width - 12, y);
            y += 6;

            g.setFont(bodyFont);
            g.setColor(dark == 1 ? 231 : 43, dark == 1 ? 236 : 52, dark == 1 ? 244 : 65);
            Vector wrapped = wrapBody(width - 26);
            for (int i = 0; i < wrapped.size(); i++) {
                String line = (String)wrapped.elementAt(i);
                if (!" ".equals(line))
                    g.drawString(line, 12, y, Graphics.TOP | Graphics.LEFT);
                y += lineHeight;
            }

            if (footer.length() > 0) {
                y += 3;
                g.setColor(dark == 1 ? 55 : 243, dark == 1 ? 66 : 247, dark == 1 ? 82 : 251);
                g.fillRoundRect(8, y, width - 16, metaFont.getHeight() + 8, 7, 7);
                g.setFont(metaFont);
                g.setColor(dark == 1 ? 180 : 94, dark == 1 ? 192 : 111, dark == 1 ? 205 : 130);
                g.drawString(fit(footer, metaFont, width - 30), 14, y + 4, Graphics.TOP | Graphics.LEFT);
            }

            g.setColor(dark == 1 ? 78 : 226, dark == 1 ? 91 : 232, dark == 1 ? 108 : 239);
            if (cardStyle == 2 || surfaceMode == 1 || cardStyle == 0)
                g.drawRoundRect(0, 0, width - 1, height - 1, 11, 11);
        }
    }

    private void pushStatValue(Vector values, int value) {
        values.addElement(new Integer(value < 0 ? 0 : value));
        while (values.size() > 12) values.removeElementAt(0);
    }

    private void showStatistics() {
        Form stats = new Form("Статистика VK4ME");
        appendVKHeader(stats, "Статистика использования");
        stats.append(new StringItem(null, "Сеанс с момента запуска приложения. Учёт трафика включает ответы и файлы, загруженные через общий загрузчик; фоновый трафик телефона не учитывается."));
        stats.append(new StringItem("Получено данных", formatBytes(totalTrafficBytes)));
        stats.append(new StringItem("Публикаций обработано", String.valueOf(totalFeedPosts)));
        stats.append(new StringItem(null, "Трафик по последним загрузкам (КБ)"));
        if (recentTraffic.size() == 0) stats.append("Пока нет данных о загрузках.");
        else stats.append(new MiniBarChart("КБ", recentTraffic));
        stats.append(new StringItem(null, "Публикации в последних обновлениях"));
        if (recentActivity.size() == 0) stats.append("Пока нет загруженных лент.");
        else stats.append(new MiniBarChart("Посты", recentActivity));
        stats.addCommand(new Command("Обновить", Command.SCREEN, 1));
        stats.addCommand(new Command("Назад", Command.BACK, 2));
        stats.setCommandListener(new CommandListener() {
            public void commandAction(Command c, Displayable d) {
                if ("Обновить".equals(c.getLabel())) showStatistics();
                else showMenu();
            }
        });
        display.setCurrent(stats);
    }

    private String formatBytes(long bytes) {
        if (bytes < 1024L) return bytes + " Б";
        if (bytes < 1048576L) return (bytes / 1024L) + " КБ";
        return (bytes / 1048576L) + " МБ";
    }

    private class MiniBarChart extends CustomItem {
        private Vector values;
        private String caption;
        MiniBarChart(String label, Vector data) { super(label); caption = label; values = data; }
        protected int getMinContentWidth() { return 180; }
        protected int getMinContentHeight() { return 94; }
        protected int getPrefContentWidth(int height) { return 220; }
        protected int getPrefContentHeight(int width) { return 112; }
        protected void paint(Graphics g, int width, int height) {
            g.setColor(themeMode == 2 ? 35 : (themeMode == 1 ? 248 : 255),
                themeMode == 2 ? 42 : (themeMode == 1 ? 249 : 255),
                themeMode == 2 ? 54 : (themeMode == 1 ? 251 : 255));
            g.fillRoundRect(0,0,width,height,7,7);
            int max = 1;
            for (int i=0;i<values.size();i++) {
                int v = ((Integer)values.elementAt(i)).intValue();
                if (v > max) max = v;
            }
            int left = 5, top = 7, bottom = height - 19;
            int usable = bottom - top;
            int slot = (width - 12) / Math.max(1, values.size());
            for (int i=0;i<values.size();i++) {
                int v = ((Integer)values.elementAt(i)).intValue();
                int barHeight = (int)(((long)v * usable) / max);
                if (barHeight < 2) barHeight = 2;
                setAccentColor(g);
                int x = left + i * slot + 1;
                g.fillRect(x, bottom - barHeight, Math.max(2, slot - 3), barHeight);
                g.setColor(themeMode == 2 ? 225 : 70, themeMode == 2 ? 230 : 80, themeMode == 2 ? 238 : 90);
                g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL));
                String value = String.valueOf(v);
                if (slot >= 16) g.drawString(value, x, bottom + 2, Graphics.TOP | Graphics.LEFT);
            }
            g.setColor(themeMode == 2 ? 220 : 90, themeMode == 2 ? 225 : 100, themeMode == 2 ? 235 : 110);
            g.drawLine(3,bottom,width-3,bottom);
        }
    }

    private void setAccentColor(Graphics g) {
        if (accentMode == 1) g.setColor(0,170,170);
        else if (accentMode == 2) g.setColor(125,85,210);
        else if (accentMode == 3) g.setColor(35,155,85);
        else g.setColor(0,119,255);
    }

    private void appendVKHeader(Form form, String section) {
        form.append(new VKHeaderItem("ВКонтакте", section));
        form.addCommand(drawerCommand);
    }

    private void appendProfileSection(String title) {
        StringItem heading = new StringItem(null, title);
        heading.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        profileForm.append(heading);
    }

    private void showProfile(final String json) {
        try {
            Hashtable root = VKJson.asObject(VKJson.parse(json));
            Hashtable error = VKJson.getObject(root, "error");
            if (error.size() > 0) { showText(VKFormatter.format("users.get", json)); return; }
            Vector users = VKJson.getArray(VKJson.asObject(root.get("response")), "items");
            if (users.size() == 0 && root.get("response") instanceof Vector) users = VKJson.asArray(root.get("response"));
            if (users.size() == 0) { showText("VK не вернул профиль."); return; }

            final Hashtable user = VKJson.asObject(users.elementAt(0));
            final String name = (VKJson.getString(user, "first_name") + " " +
                VKJson.getString(user, "last_name")).trim();
            final String id = VKJson.getString(user, "id");
            String photo = VKJson.getString(user, "photo_max_orig");
            if (photo.length() == 0) photo = VKJson.getString(user, "photo_400_orig");
            if (photo.length() == 0) photo = VKJson.getString(user, "photo_max");
            if (photo.length() == 0) photo = VKJson.getString(user, "photo_200_orig");
            if (photo.length() == 0) photo = VKJson.getString(user, "photo_200");
            if (photo.length() == 0) photo = VKJson.getString(user, "photo_100");
            currentAvatarUrl = photo;
            currentProfileId = id;

            final String avatarUrl = photo;
            final String city = VKJson.getString(VKJson.getObject(user, "city"), "title");
            final String status = VKJson.getString(user, "status");
            final String online = VKJson.getString(user, "online");
            final String bdate = VKJson.getString(user, "bdate");
            final String domain = VKJson.getString(user, "domain");
            final String homeTown = VKJson.getString(user, "home_town");
            final String site = VKJson.getString(user, "site");
            final String about = VKJson.getString(user, "about");
            final String activities = VKJson.getString(user, "activities");
            final String interests = VKJson.getString(user, "interests");
            final String books = VKJson.getString(user, "books");
            final String movies = VKJson.getString(user, "movies");
            final String music = VKJson.getString(user, "music");
            final String relation = VKJson.getString(user, "relation");
            final String followers = VKJson.getString(user, "followers_count");
            final String canMessage = VKJson.getString(user, "can_write_private_message");
            final String closed = VKJson.getString(user, "is_closed");
            final String verified = VKJson.getString(user, "verified");
            final Hashtable counters = VKJson.getObject(user, "counters");
            final String friendsCount = VKJson.getString(counters, "friends");
            final String photosCount = VKJson.getString(counters, "photos");
            final String videosCount = VKJson.getString(counters, "videos");
            final String groupsCount = VKJson.getString(counters, "groups");
            final String audiosCount = VKJson.getString(counters, "audios");
            final String lastSeen = VKJson.getString(VKJson.getObject(user, "last_seen"), "time");
            final String platform = VKJson.getString(VKJson.getObject(user, "last_seen"), "platform");

            showText("Загружаю профиль...");
            Thread worker = new Thread(new Runnable() {
                public void run() {
                    Image avatar = null;
                    try { if (avatarUrl.length() > 0) avatar = downloadFeedImage(avatarUrl); }
                    catch (Exception ignored) { }
                    final Image loaded = avatar;
                    display.callSerially(new Runnable() {
                        public void run() {
                            profileForm = new Form(name.length() == 0 ? "Профиль VK" : name);
                            appendVKHeader(profileForm, "Профиль пользователя");
                            String presenceText = "1".equals(online) ? "● В сети" : "○ Не в сети";
                            if ("1".equals(verified)) presenceText += "  ✓";
                            profileForm.append(new ProfileBannerItem(name, id, presenceText));
                            if (loaded != null) {
                                ImageItem avatarItem = new ImageItem(null, loaded, ImageItem.LAYOUT_CENTER, "Аватар недоступен");
                                avatarItem.setDefaultCommand(avatarOpenCommand);
                                avatarItem.setItemCommandListener(VK4MENext.this);
                                profileForm.append(avatarItem);
                            } else {
                                profileForm.append(new StringItem("Фотография", "Аватар недоступен"));
                            }
                            profileForm.append(new ProfileStatsItem(friendsCount, photosCount, videosCount, followers));
                            profileForm.append(new StringItem("Имя", name));
                            profileForm.append(new StringItem("ID", "id" + id));
                            if (domain.length() > 0) profileForm.append(new StringItem("Адрес", "vk.com/" + domain));
                            if ("1".equals(verified)) profileForm.append(new StringItem("Страница", "Подтверждённая"));
                            appendProfileSection("ИНФОРМАЦИЯ");
                            if (status.length() > 0) profileForm.append(new StringItem("Статус", status));
                            if (city.length() > 0) profileForm.append(new StringItem("Город", city));
                            if (homeTown.length() > 0) profileForm.append(new StringItem("Родной город", homeTown));
                            if (bdate.length() > 0) profileForm.append(new StringItem("День рождения", bdate));
                            if (relation.length() > 0) profileForm.append(new StringItem("Семейное положение", relation));
                            if (lastSeen.length() > 0 && !"1".equals(online)) profileForm.append(new StringItem("Последний визит", lastSeen));
                            if (platform.length() > 0 && "1".equals(online)) profileForm.append(new StringItem("Устройство", platform));
                            if (activities.length() > 0) profileForm.append(new StringItem("Деятельность", activities));
                            if (groupsCount.length() > 0) profileForm.append(new StringItem("Сообщества", groupsCount));
                            appendProfileSection("ИНТЕРЕСЫ"); 
                            if (interests.length() > 0) profileForm.append(new StringItem("Интересы", interests));
                            if (music.length() > 0) profileForm.append(new StringItem("Любимая музыка", music));
                            if (movies.length() > 0) profileForm.append(new StringItem("Любимые фильмы", movies));
                            if (books.length() > 0) profileForm.append(new StringItem("Любимые книги", books));
                            if (about.length() > 0) profileForm.append(new StringItem("О себе", about));
                            if (site.length() > 0) profileForm.append(new StringItem("Сайт", site));
                            if ("1".equals(closed)) profileForm.append(new StringItem("Приватность", "Закрытый профиль"));

                            if (avatarUrl.length() > 0) profileForm.addCommand(avatarOpenCommand);
                            profileForm.addCommand(profilePhotosCommand);
                            if (ownProfileView) profileForm.addCommand(createWallPostCommand);
                            profileForm.addCommand(profileFriendsCommand);
        profileForm.addCommand(profileAlbumsCommand);
        profileForm.addCommand(addFriendCommand);
                            if (!"0".equals(canMessage)) profileForm.addCommand(profileMessageCommand);
                            profileForm.addCommand(new Command("Назад", Command.BACK, 3));
                            profileForm.setCommandListener(VK4MENext.this);
                            display.setCurrent(profileForm);
                            request("wall.get?owner_id=" + encode(currentProfileId) + "&count=20&filter=owner");
                        }
                    });
                }
            });
            worker.start();
        } catch (Exception e) { showText("Ошибка профиля: " + e.toString()); }
    }

    private void openAvatar(final String url) {
        showText("Открываю аватар...");
        Thread worker = new Thread(new Runnable() {
            public void run() {
                final Image avatar = downloadFeedImage(url);
                display.callSerially(new Runnable() {
                    public void run() {
                        if (avatar == null) { showText("Не удалось загрузить аватар."); return; }
                        Form view = new Form("Аватар VK");
                        view.append(new ImageItem(null, avatar, ImageItem.LAYOUT_CENTER, "Аватар недоступен"));
                        view.addCommand(new Command("Назад", Command.BACK, 1));
                        view.setCommandListener(new CommandListener() {
                            public void commandAction(Command cmd, Displayable d) { display.setCurrent(profileForm); }
                        });
                        display.setCurrent(view);
                    }
                });
            }
        });
        worker.start();
    }


    private void showProfileWall(final String json) {
        showText("Формирую стену профиля...");
        Thread worker = new Thread(new Runnable() {
            public void run() {
                try {
                    Hashtable root = VKJson.asObject(VKJson.parse(json));
                    Hashtable error = VKJson.getObject(root, "error");
                    if (error.size() > 0) {
                        final String message = VKFormatter.format("wall.get", json);
                        display.callSerially(new Runnable() {
                            public void run() { showText(message); }
                        });
                        return;
                    }
                    Hashtable response = VKJson.getObject(root, "response");
                    Vector posts = VKJson.getArray(response, "items");
                    final Vector postTexts = new Vector();
                    final Vector postPhotos = new Vector();
                    final Vector postIds = new Vector();
                    final Vector ownerIds = new Vector();
                    int limit = posts.size();
                    if (limit > 15) limit = 15;
                    for (int i = 0; i < limit; i++) {
                        Hashtable post = VKJson.asObject(posts.elementAt(i));
                        StringBuffer text = new StringBuffer();
                        text.append("ЗАПИСЬ ").append(i + 1).append("\n");
                        String date = VKJson.getString(post, "date");
                        if (date.length() > 0) text.append(date).append("\n");
                        String body = VKJson.getString(post, "text");
                        text.append(body.length() == 0 ? "[Публикация с вложениями]" : body);
                        Hashtable likes = VKJson.getObject(post, "likes");
                        Hashtable comments = VKJson.getObject(post, "comments");
                        Hashtable reposts = VKJson.getObject(post, "reposts");
                        text.append("\n\n♥ ").append(VKJson.getString(likes, "count"));
                        text.append("   Комментарии: ").append(VKJson.getString(comments, "count"));
                        text.append("   Репосты: ").append(VKJson.getString(reposts, "count"));
                        text.append("\n--------------------------------");
                        postTexts.addElement(text.toString());
                        postIds.addElement(VKJson.getString(post, "id"));
                        String ownerId = VKJson.getString(post, "owner_id");
                        if (ownerId.length() == 0) ownerId = currentProfileId;
                        ownerIds.addElement(ownerId);
                        Vector urls = new Vector();
                        collectFeedPhotoUrls(post, urls, 0);
                        postPhotos.addElement(urls);
                    }
                    final Vector loaded = new Vector();
                    for (int i = 0; i < postPhotos.size(); i++) {
                        Vector urls = (Vector)postPhotos.elementAt(i);
                        Vector images = new Vector();
                        for (int j = 0; j < urls.size(); j++) {
                            Image image = downloadFeedImage((String)urls.elementAt(j));
                            if (image != null) images.addElement(image);
                        }
                        loaded.addElement(images);
                    }
                    display.callSerially(new Runnable() {
                        public void run() {
                            boolean inlineOwnWall = profileForm != null;
                            Form wall = inlineOwnWall ? profileForm : new Form("Профиль и стена VK");
                            if (!inlineOwnWall) appendVKHeader(wall, "Профиль и публикации");
                            if (!inlineOwnWall) profileWallForm = wall;
                            wallPostItems.removeAllElements();
                            wallPostIds.removeAllElements();
                            wallPostOwnerIds.removeAllElements();
                            wall.append(new StringItem(null, "Публикации пользователя id" + currentProfileId + "\n"));
                            for (int i = 0; i < postTexts.size(); i++) {
                                StringItem postItem = new StringItem(null, (String)postTexts.elementAt(i));
                                postItem.setDefaultCommand(postCommentsCommand);
                                postItem.addCommand(postLikeCommand);
                                postItem.setItemCommandListener(VK4MENext.this);
                                wallPostItems.addElement(postItem);
                                wallPostIds.addElement(postIds.elementAt(i));
                                wallPostOwnerIds.addElement(ownerIds.elementAt(i));
                                wall.append(postItem);
                                Vector images = (Vector)loaded.elementAt(i);
                                for (int j = 0; j < images.size(); j++) {
                                    wall.append(new ImageItem(null, (Image)images.elementAt(j),
                                        ImageItem.LAYOUT_CENTER, "Фото недоступно"));
                                }
                                wall.append(new StringItem(null, " "));
                            }
                            if (postTexts.size() == 0) wall.append("На стене нет доступных записей.");
                            if (inlineOwnWall) {
                                wall.append(new StringItem(null, " "));
                                if (ownProfileView) wall.addCommand(createWallPostCommand);
                                wall.setCommandListener(VK4MENext.this);
                                display.setCurrent(profileForm);
                            } else {
                                wall.addCommand(new Command("Назад", Command.BACK, 1));
                                wall.setCommandListener(new CommandListener() {
                                    public void commandAction(Command c, Displayable d) {
                                        display.setCurrent(profileForm);
                                    }
                                });
                                display.setCurrent(wall);
                            }
                        }
                    });
                } catch (Exception e) {
                    final String message = "Ошибка загрузки стены: " + e.toString();
                    display.callSerially(new Runnable() {
                        public void run() { showText(message); }
                    });
                }
            }
        });
        worker.start();
    }


    private void showWallComments(final String json) {
        try {
            Hashtable root = VKJson.asObject(VKJson.parse(json));
            Hashtable error = VKJson.getObject(root, "error");
            if (error.size() > 0) {
                showText(VKFormatter.format("wall.getComments", json));
                return;
            }
            Hashtable response = VKJson.getObject(root, "response");
            Vector comments = VKJson.getArray(response, "items");
            Vector profiles = VKJson.getArray(response, "profiles");
            Vector groups = VKJson.getArray(response, "groups");
            Form form = new Form("Комментарии");
            appendVKHeader(form, "Обсуждение публикации");
            form.append("Запись #" + currentCommentsPostId + "\n");
            for (int i = 0; i < comments.size(); i++) {
                Hashtable comment = VKJson.asObject(comments.elementAt(i));
                String from = VKJson.getString(comment, "from_id");
                String author = "ID " + from;
                for (int j = 0; j < profiles.size(); j++) {
                    Hashtable user = VKJson.asObject(profiles.elementAt(j));
                    if (from.equals(VKJson.getString(user, "id"))) {
                        author = VKJson.getString(user, "first_name") + " " +
                            VKJson.getString(user, "last_name");
                        break;
                    }
                }
                for (int j = 0; j < groups.size(); j++) {
                    Hashtable group = VKJson.asObject(groups.elementAt(j));
                    if (("-" + VKJson.getString(group, "id")).equals(from)) {
                        author = VKJson.getString(group, "name");
                        break;
                    }
                }
                String body = VKJson.getString(comment, "text");
                String date = VKJson.getString(comment, "date");
                Hashtable likes = VKJson.getObject(comment, "likes");
                StringBuffer line = new StringBuffer();
                line.append(author);
                if (date.length() > 0) line.append("\n").append(date);
                line.append("\n").append(body.length() == 0 ? "[Комментарий без текста]" : body);
                String likeCount = VKJson.getString(likes, "count");
                if (likeCount.length() > 0) line.append("\n♥ ").append(likeCount);
                line.append("\n------------------------------");
                form.append(new StringItem(null, line.toString()));
            }
            if (comments.size() == 0) form.append("Комментарии не найдены или закрыты настройками приватности.");
            form.addCommand(addCommentCommand);
            form.addCommand(new Command("Назад", Command.BACK, 1));
            form.setCommandListener(new CommandListener() {
                public void commandAction(Command c, Displayable d) {
                    if (c == addCommentCommand) showCommentForm();
                    else if (profileWallForm != null) display.setCurrent(profileWallForm);
                    else showText("Возврат к стене недоступен.");
                }
            });
            display.setCurrent(form);
        } catch (Exception e) {
            showText("Ошибка разбора комментариев: " + e.toString());
        }
    }

    private void showCommentForm() {
        commentForm = new Form("Новый комментарий");
        appendVKHeader(commentForm, "Новый комментарий");
        commentForm.append("Текст комментария к записи #" + currentCommentsPostId + ":");
        commentField = new TextField("Комментарий:", "", 3500, TextField.ANY);
        commentForm.append(commentField);
        commentForm.addCommand(submitCommand);
        commentForm.addCommand(new Command("Назад", Command.BACK, 2));
        commentForm.setCommandListener(this);
        display.setCurrent(commentForm);
    }

    private void showFriendResults(String json) {
        try {
            Hashtable root = VKJson.asObject(VKJson.parse(json));
            Hashtable error = VKJson.getObject(root, "error");
            if (error.size() > 0) {
                showText(VKFormatter.format("friends.get", json));
                return;
            }

            Object response = root.get("response");
            Vector items;
            if (response instanceof Hashtable) {
                items = VKJson.getArray(VKJson.asObject(response), "items");
            } else {
                items = VKJson.asArray(response);
            }

            if (pageOffset == 0 || friendList == null) {
                friendIds.removeAllElements();
                friendList = new List("Мои друзья", Choice.IMPLICIT);
            }

            int added = 0;
            for (int i = 0; i < items.size(); i++) {
                Hashtable user = VKJson.asObject(items.elementAt(i));
                String id = VKJson.getString(user, "id");
                if (id.length() == 0) continue;

                String name = VKJson.getString(user, "first_name") +
                    " " + VKJson.getString(user, "last_name");
                String city = VKJson.getString(
                    VKJson.getObject(user, "city"), "title");
                String online = VKJson.getString(user, "online");

                if (city.length() > 0) name += " / " + city;
                if ("1".equals(online)) name += " [онлайн]";

                friendIds.addElement(id);
                friendList.append(name, null);
                added++;
            }

            if (friendIds.size() == 0) {
                showText("Список друзей пуст или VK не вернул данные.");
                return;
            }

            if (added == 0) {
                showText("Больше друзей нет.");
                return;
            }

            friendList.setSelectCommand(openUserCommand);
            friendList.addCommand(nextPageCommand);
            friendList.addCommand(new Command("Назад", Command.BACK, 2));
            friendList.setCommandListener(this);
            display.setCurrent(friendList);
        } catch (Exception e) {
            showText("Ошибка списка друзей: " + e.toString());
        }
    }
    private void showUserSearchResults(String json) {
        try {
            Hashtable root = VKJson.asObject(VKJson.parse(json));
            Hashtable error = VKJson.getObject(root, "error");
            if (error.size() > 0) { showText(VKFormatter.format("users.search", json)); return; }
            Hashtable response = VKJson.getObject(root, "response");
            Vector items = VKJson.getArray(response, "items");
            profileCardItems.removeAllElements();
            profileCardIds.removeAllElements();
            userCardsForm = new Form("Пользователи VK");
            appendVKHeader(userCardsForm, "Результаты поиска");
            for (int i = 0; i < items.size(); i++) {
                Hashtable user = VKJson.asObject(items.elementAt(i));
                String id = VKJson.getString(user, "id");
                if (id.length() == 0) continue;
                String name = (VKJson.getString(user, "first_name") + " " + VKJson.getString(user, "last_name")).trim();
                String city = VKJson.getString(VKJson.getObject(user, "city"), "title");
                String online = "1".equals(VKJson.getString(user, "online")) ? "● В сети" : "○ Не в сети";
                ProfileResultCardItem card = new ProfileResultCardItem(name, "id" + id,
                    city.length() > 0 ? city : online, online);
                card.setDefaultCommand(openUserCommand);
                card.setItemCommandListener(VK4MENext.this);
                profileCardItems.addElement(card);
                profileCardIds.addElement(id);
                userCardsForm.append(card);
            }
            if (profileCardIds.size() == 0) { showText("Ничего не найдено."); return; }
            userCardsForm.addCommand(new Command("Назад", Command.BACK, 2));
            userCardsForm.setCommandListener(this);
            display.setCurrent(userCardsForm);
        } catch (Exception e) { showText("Ошибка поиска: " + e.toString()); }
    }
    private void showGroupSearchForm() {
        groupSearchForm = new Form("Поиск сообществ");
        appendVKHeader(groupSearchForm, "Поиск сообществ");
        groupSearchForm.append("Название или часть названия:");
        groupSearchField = new TextField("Поиск:", "", 80, TextField.ANY);
        groupSearchForm.append(groupSearchField);
        groupSearchForm.addCommand(submitCommand);
        groupSearchForm.addCommand(new Command("Назад", Command.BACK, 2));
        groupSearchForm.setCommandListener(this);
        display.setCurrent(groupSearchForm);
    }

    private void showWallPostForm() {
        wallPostForm = new Form("Новая запись");
        wallPostForm.append("Текст записи на своей стене:");
        wallPostField = new TextField("Текст:", "", 3500, TextField.ANY);
        wallPostForm.append(wallPostField);
        wallPostForm.addCommand(submitCommand);
        wallPostForm.addCommand(wallPostBackCommand);
        wallPostForm.setCommandListener(this);
        display.setCurrent(wallPostForm);
    }

    private void showSearchForm() {
        searchForm = new Form("Поиск VK");
        searchForm.append("Имя или фамилия пользователя:");
        searchField = new TextField("Поиск:", "", 80, TextField.ANY);
        searchForm.append(searchField);
        searchForm.addCommand(submitCommand);
        searchForm.addCommand(new Command("Назад", Command.BACK, 2));
        searchForm.setCommandListener(this);
        display.setCurrent(searchForm);
    }

    private void showAlbumList(String json) {
        try {
            Hashtable root = VKJson.asObject(VKJson.parse(json));
            Hashtable error = VKJson.getObject(root, "error");
            if (error.size() > 0) {
                showText(VKFormatter.format("photos.getAlbums", json));
                return;
            }
            Hashtable response = VKJson.getObject(root, "response");
            Vector items = VKJson.getArray(response, "items");
            albumIds.removeAllElements();
            albumList = new List("Альбомы VK", Choice.IMPLICIT);
            for (int i = 0; i < items.size(); i++) {
                Hashtable album = VKJson.asObject(items.elementAt(i));
                String id = VKJson.getString(album, "id");
                if (id.length() == 0) continue;
                String title = VKJson.getString(album, "title");
                if (title.length() == 0) title = "Альбом " + id;
                String size = VKJson.getString(album, "size");
                if (size.length() > 0) title += " (" + size + ")";
                albumIds.addElement(id);
                albumList.append(title, null);
            }
            if (albumIds.size() == 0) {
                showText("Альбомы не найдены или доступ закрыт.\\n" + VKFormatter.format("photos.getAlbums", json));
                return;
            }
            albumList.setSelectCommand(openAlbumCommand);
            albumList.addCommand(new Command("Назад", Command.BACK, 2));
            albumList.setCommandListener(this);
            display.setCurrent(albumList);
        } catch (Exception e) {
            showText("Ошибка списка альбомов: " + e.toString());
        }
    }

    private void requestPhotos() {
        if (pagedMethod == null) pagedMethod = "photos.get?album_id=profile&count=20&photo_sizes=1";
        currentMethod = pagedMethod + "&offset=" + pageOffset;
        showText("Загружаю список фотографий...");
        final String method = currentMethod;
        Thread worker = new Thread(new Runnable() {
            public void run() {
                HttpConnection con = null;
                InputStream in = null;
                try {
                    String url = API + method + "&access_token=" + encode(token) + "&v=" + VERSION;
                    byte[] responseData = downloadBytesWithRetry(url, "Список фотографий");
                    final String json = new String(responseData, "UTF-8");
                    display.callSerially(new Runnable() {
                        public void run() { showPhotoList(json); }
                    });
                } catch (Exception e) {
                    final String error = e.toString();
                    display.callSerially(new Runnable() { public void run() { showText("Ошибка загрузки фото:\n" + error); } });
                } finally {
                    try { if (in != null) in.close(); if (con != null) con.close(); } catch (Exception ignored) { }
                }
            }
        });
        worker.start();
    }

    private void showPhotoList(String json) {
        try {
            Hashtable root = VKJson.asObject(VKJson.parse(json));
            Hashtable error = VKJson.getObject(root, "error");
            if (error.size() > 0) { showText(VKFormatter.format(currentMethod, json)); return; }
            Hashtable response = VKJson.getObject(root, "response");
            Vector items = VKJson.getArray(response, "items");
            photoUrls.removeAllElements();
            photoLabels.removeAllElements();
            photoIds.removeAllElements();
            photoOwnerIds.removeAllElements();
            photoList = new List("Фотографии VK", Choice.IMPLICIT);
            for (int i = 0; i < items.size(); i++) {
                Hashtable photo = VKJson.asObject(items.elementAt(i));
                String caption = VKJson.getString(photo, "text");
                if (caption.length() == 0) caption = "Фото " + (i + 1);
                Vector sizes = VKJson.getArray(photo, "sizes");
                String imageUrl = choosePhotoUrl(sizes);
                if (imageUrl.length() > 0) {
                    photoUrls.addElement(imageUrl);
                    photoLabels.addElement(caption);
                    photoIds.addElement(VKJson.getString(photo, "id"));
                    String ownerId = VKJson.getString(photo, "owner_id");
                    if (ownerId.length() == 0) ownerId = currentAlbumOwnerId;
                    photoOwnerIds.addElement(ownerId);
                    photoList.append(caption, null);
                }
            }
            if (photoUrls.size() == 0) { showText("Фотографии не найдены или VK не разрешил доступ.\n\n" + VKFormatter.format(currentMethod, json)); return; }
            photoList.setSelectCommand(photoOpenCommand);
            photoList.addCommand(photoLikeCommand);
            photoList.addCommand(nextPageCommand);
            photoList.addCommand(new Command("Назад", Command.BACK, 2));
            photoList.setCommandListener(this);
            display.setCurrent(photoList);
        } catch (Exception e) { showText("Ошибка списка фотографий: " + e.toString()); }
    }

    private String choosePhotoUrl(Vector sizes) {
        String small = "";
        String medium = "";
        for (int i = 0; i < sizes.size(); i++) {
            Hashtable size = VKJson.asObject(sizes.elementAt(i));
            String type = VKJson.getString(size, "type");
            String url = VKJson.getString(size, "url");
            if (url.length() == 0) continue;
            if ("m".equals(type) || "s".equals(type)) small = url;
            if ("x".equals(type) || "y".equals(type)) medium = url;
        }
        if (small.length() > 0) return small;
        return medium;
    }

    private void openPhoto(final String url) {
        showText("Загружаю фотографию...");
        Thread worker = new Thread(new Runnable() {
            public void run() {
                HttpConnection con = null;
                InputStream in = null;
                try {
                    byte[] photoData = downloadBytesWithRetry(url, "Открываю фотографию");
                    Image image = Image.createImage(photoData, 0, photoData.length);
                    final Image loaded = image;
                    display.callSerially(new Runnable() {
                        public void run() {
                            Form view = new Form("Фото VK");
                            ImageItem item = new ImageItem(null, loaded, ImageItem.LAYOUT_CENTER, "Изображение недоступно");
                            view.append(item);
                            view.addCommand(new Command("Назад", Command.BACK, 1));
                            view.setCommandListener(new CommandListener() {
                                public void commandAction(Command c, Displayable d) { display.setCurrent(photoList); }
                            });
                            display.setCurrent(view);
                        }
                    });
                } catch (Exception e) {
                    final String error = e.toString();
                    display.callSerially(new Runnable() { public void run() { showText("Не удалось открыть фото:\n" + error); } });
                } finally {
                    try { if (in != null) in.close(); if (con != null) con.close(); } catch (Exception ignored) { }
                }
            }
        });
        worker.start();
    }

    private void showPeerForm(boolean sending) {
        peerForm = new Form(sending ? "Новое сообщение" : "Открыть диалог");
        appendVKHeader(peerForm, "Сообщения");
        peerForm.append(sending ? "ID пользователя:" : "peer_id собеседника:");
        peerField = new TextField("ID:", "", 32, TextField.NUMERIC);
        peerForm.append(peerField);
        peerForm.addCommand(submitCommand);
        peerForm.addCommand(new Command("Назад", Command.BACK, 2));
        peerForm.setCommandListener(this);
        display.setCurrent(peerForm);
    }

    private void showSendForm(String peer) {
        sendForm = new Form("Новое сообщение");
        appendVKHeader(sendForm, "Новое сообщение");
        sendForm.append("Получатель ID: " + peer);
        peerField = new TextField("ID:", peer, 32, TextField.NUMERIC);
        sendForm.append(peerField);
        messageField = new TextField("Текст:", "", 3500, TextField.ANY);
        sendForm.append(messageField);
        sendForm.addCommand(submitCommand);
        sendForm.addCommand(new Command("Назад", Command.BACK, 2));
        sendForm.setCommandListener(this);
        display.setCurrent(sendForm);
    }

    private void showVoiceForm() {
        voiceForm = new Form("Голосовое сообщение");
        appendVKHeader(voiceForm, "Голосовые сообщения");
        voiceForm.append("Запись через микрофон (если поддерживается телефоном).");
        voiceForm.append("Для VK требуется OGG Opus. Если телефон создаст другой формат, отправка будет остановлена.");
        voicePeerField = new TextField("ID получателя:", "", 24, TextField.NUMERIC);
        voicePathField = new TextField("Путь к OGG-файлу:", "file:///E:/voice.ogg", 180, TextField.ANY);
        voiceForm.append(voicePeerField);
        voiceForm.append(voicePathField);
        voiceForm.addCommand(recordStartCommand);
        voiceForm.addCommand(recordStopCommand);
        voiceForm.addCommand(voiceCommand);
        voiceForm.addCommand(new Command("Назад", Command.BACK, 2));
        voiceForm.setCommandListener(this);
        display.setCurrent(voiceForm);
    }

    private void startVoiceRecording() {
        try {
            if (voiceRecorder != null) {
                showText("Запись уже запущена.");
                return;
            }
            recordedVoice = new ByteArrayOutputStream();
            voiceRecorder = Manager.createPlayer("capture://audio");
            voiceRecorder.realize();
            voiceRecordControl = (RecordControl)voiceRecorder.getControl("RecordControl");
            if (voiceRecordControl == null) {
                voiceRecorder.close();
                voiceRecorder = null;
                showText("Телефон не предоставляет RecordControl для записи.");
                return;
            }
            voiceRecordControl.setRecordStream(recordedVoice);
            voiceRecordControl.startRecord();
            voiceRecorder.start();
            showText("Идёт запись с микрофона. Вернись к форме и выбери «Остановить и отправить».");
        } catch (Exception e) {
            releaseVoiceRecorder();
            showText("Не удалось начать запись: " + e.toString());
        }
    }

    private void stopAndSendVoiceRecording() {
        try {
            if (voiceRecorder == null || voiceRecordControl == null) {
                showText("Сначала начни запись.");
                return;
            }
            voiceRecordControl.stopRecord();
            voiceRecordControl.commit();
            try { voiceRecorder.stop(); } catch (Exception ignored) { }
            voiceRecorder.close();
            voiceRecorder = null;
            voiceRecordControl = null;
            byte[] data = recordedVoice.toByteArray();
            recordedVoice = null;
            if (data.length < 16) {
                showText("Запись слишком короткая или пустая.");
                return;
            }
            if (!isOggOpus(data)) {
                showText("Запись не содержит OGG Opus (OpusHead). Телефон мог выдать AMR или другой формат. Файл не отправлен.");
                return;
            }
            String peer = voicePeerField.getString().trim();
            if (peer.length() == 0) {
                showText("Укажи ID получателя перед записью.");
                return;
            }
            sendVoiceBytes(peer, data);
        } catch (Exception e) {
            releaseVoiceRecorder();
            showText("Ошибка остановки записи: " + e.toString());
        }
    }

    private void releaseVoiceRecorder() {
        try { if (voiceRecorder != null) voiceRecorder.close(); } catch (Exception ignored) { }
        voiceRecorder = null;
        voiceRecordControl = null;
        recordedVoice = null;
    }

    private boolean isOggOpus(byte[] data) {
        if (data == null || data.length < 36 ||
            data[0] != 'O' || data[1] != 'g' ||
            data[2] != 'g' || data[3] != 'S') return false;
        byte[] marker = new byte[] {
            'O','p','u','s','H','e','a','d'
        };
        for (int i = 4; i <= data.length - marker.length; i++) {
            boolean match = true;
            for (int j = 0; j < marker.length; j++) {
                if (data[i + j] != marker[j]) {
                    match = false;
                    break;
                }
            }
            if (match) return true;
        }
        return false;
    }

    private String readHttpText(String url, String method, byte[] body,
                                String contentType) throws Exception {
        HttpConnection con = null;
        InputStream in = null;
        try {
            con = (HttpConnection)Connector.open(url);
            con.setRequestMethod(method);
            con.setRequestProperty("User-Agent", "VK4ME-NEXT/0.4");
            if (body != null) {
                con.setRequestProperty("Content-Type", contentType);
                con.setRequestProperty("Content-Length", String.valueOf(body.length));
                OutputStream out = con.openOutputStream();
                out.write(body);
                out.flush();
                out.close();
            }
            int status = con.getResponseCode();
            if (status < 200 || status >= 300) throw new IOException("HTTP " + status);
            in = con.openInputStream();
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] buffer = new byte[512];
            int n;
            int total = 0;
            while ((n = in.read(buffer)) != -1) {
                total += n;
                bytes.write(buffer, 0, n);
            }
            return new String(bytes.toByteArray(), "UTF-8");
        } finally {
            try { if (in != null) in.close(); } catch (Exception ignored) { }
            try { if (con != null) con.close(); } catch (Exception ignored) { }
        }
    }

    private byte[] readVoiceFile(String filePath) throws Exception {
        InputConnection file = null;
        InputStream in = null;
        try {
            file = (InputConnection)Connector.open(filePath);
            in = file.openInputStream();
            ByteArrayOutputStream audio = new ByteArrayOutputStream();
            byte[] buffer = new byte[512];
            int n;
            while ((n = in.read(buffer)) != -1) {
                audio.write(buffer, 0, n);
            }
            return audio.toByteArray();
        } finally {
            try { if (in != null) in.close(); } catch (Exception ignored) { }
            try { if (file != null) file.close(); } catch (Exception ignored) { }
        }
    }

    private byte[] makeVoiceMultipart(byte[] audioBytes, String boundary)
            throws Exception {
        if (audioBytes == null || audioBytes.length == 0) {
            throw new IOException("Пустой голосовой файл.");
        }
        if (!isOggOpus(audioBytes)) throw new IOException("Файл не является OGG-контейнером.");
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        String head = "--" + boundary + "\r\n" +
            "Content-Disposition: form-data; name=\"file\"; filename=\"voice.ogg\"\r\n" +
            "Content-Type: audio/ogg\r\n\r\n";
        body.write(head.getBytes("UTF-8"));
        body.write(audioBytes);
        body.write(("\r\n--" + boundary + "--\r\n").getBytes("UTF-8"));
        return body.toByteArray();
    }

    private void sendVoiceFile(final String peer, final String filePath) {
        Thread worker = new Thread(new Runnable() {
            public void run() {
                try {
                    byte[] data = readVoiceFile(filePath);
                    if (!isOggOpus(data)) throw new IOException("Нужен именно OGG Opus: в файле должен присутствовать OpusHead.");
                    sendVoiceBytesNow(peer, data);
                } catch (final Exception e) {
                    display.callSerially(new Runnable() {
                        public void run() { showText("Не удалось отправить файл: " + e.toString()); }
                    });
                }
            }
        });
        showText("Читаю аудиофайл...");
        worker.start();
    }

    private void sendVoiceBytes(final String peer, final byte[] data) {
        showText("Подготавливаю голосовое сообщение...");
        Thread worker = new Thread(new Runnable() {
            public void run() {
                try {
                    sendVoiceBytesNow(peer, data);
                } catch (final Exception e) {
                    display.callSerially(new Runnable() {
                        public void run() { showText("Не удалось отправить голосовое: " + e.toString()); }
                    });
                }
            }
        });
        worker.start();
    }

    private void sendVoiceBytesNow(String peer, byte[] audioBytes) throws Exception {
        String serverJson = readHttpText(API +
            "docs.getMessagesUploadServer?type=audio_message&peer_id=" +
            encode(peer) + "&access_token=" + encode(token) +
            "&v=" + VERSION, HttpConnection.GET, null, null);
        Hashtable serverRoot = VKJson.asObject(VKJson.parse(serverJson));
        Hashtable serverError = VKJson.getObject(serverRoot, "error");
        if (serverError.size() > 0) throw new IOException(VKJson.getString(serverError, "error_msg"));
        Hashtable serverResponse = VKJson.getObject(serverRoot, "response");
        String uploadUrl = VKJson.getString(serverResponse, "upload_url");
        if (uploadUrl.length() == 0) throw new IOException("VK не вернул upload_url");

        String boundary = "----VK4MEVoiceBoundary7MA4YWxk";
        byte[] multipart = makeVoiceMultipart(audioBytes, boundary);
        String uploadJson = readHttpText(uploadUrl, HttpConnection.POST,
            multipart, "multipart/form-data; boundary=" + boundary);
        Hashtable uploadRoot = VKJson.asObject(VKJson.parse(uploadJson));
        String fileValue = VKJson.getString(uploadRoot, "file");
        if (fileValue.length() == 0) throw new IOException("Сервер загрузки не вернул file");

        String saveJson = readHttpText(API + "docs.save?file=" +
            encode(fileValue) + "&title=voice.ogg&access_token=" +
            encode(token) + "&v=" + VERSION, HttpConnection.GET, null, null);
        Hashtable saveRoot = VKJson.asObject(VKJson.parse(saveJson));
        Hashtable saveError = VKJson.getObject(saveRoot, "error");
        if (saveError.size() > 0) throw new IOException(VKJson.getString(saveError, "error_msg"));
        Vector saved = VKJson.asArray(saveRoot.get("response"));
        if (saved.size() == 0) throw new IOException("docs.save вернул пустой ответ");
        Hashtable savedItem = VKJson.asObject(saved.elementAt(0));
        Hashtable audioMessage = VKJson.getObject(savedItem, "audio_message");
        String owner = VKJson.getString(audioMessage, "owner_id");
        String docId = VKJson.getString(audioMessage, "id");
        String access = VKJson.getString(audioMessage, "access_key");
        if (owner.length() == 0 || docId.length() == 0) {
            throw new IOException("VK не вернул данные голосового файла");
        }
        String attachment = "doc" + owner + "_" + docId;
        if (access.length() > 0) attachment += "_" + access;
        int randomId = (int)(System.currentTimeMillis() % 2147483647L);
        String sendJson = readHttpText(API + "messages.send?peer_id=" +
            encode(peer) + "&random_id=" + randomId + "&attachment=" +
            encode(attachment) + "&access_token=" + encode(token) +
            "&v=" + VERSION, HttpConnection.GET, null, null);
        Hashtable sendRoot = VKJson.asObject(VKJson.parse(sendJson));
        Hashtable sendError = VKJson.getObject(sendRoot, "error");
        if (sendError.size() > 0) throw new IOException(VKJson.getString(sendError, "error_msg"));
        display.callSerially(new Runnable() {
            public void run() { showText("Голосовое сообщение отправлено."); }
        });
    }

    private void showSettings() {
        final Form settings = new Form("Настройки VK4ME");
        settings.append("Настрой параметры загрузки. Изменения сохраняются в телефоне.");
        final ChoiceGroup postCount = new ChoiceGroup("Публикаций за загрузку", Choice.POPUP);
        postCount.append("5 публикаций", null);
        postCount.append("10 публикаций", null);
        postCount.append("20 публикаций", null);
        postCount.setSelectedIndex(feedPostCount == 5 ? 0 : (feedPostCount == 20 ? 2 : 1), true);
        final ChoiceGroup photoCount = new ChoiceGroup("Фотографий на публикацию", Choice.POPUP);
        photoCount.append("Не показывать фото", null);
        photoCount.append("До 1 фото", null);
        photoCount.append("До 2 фото", null);
        photoCount.setSelectedIndex(feedPhotoLimit == 0 ? 0 : (feedPhotoLimit == 1 ? 1 : 2), true);
        settings.append(postCount);
        settings.append(photoCount);
        final ChoiceGroup themeChoice = new ChoiceGroup("Тема оформления", Choice.POPUP);
        themeChoice.append("Синяя VK", null);
        themeChoice.append("Светлая", null);
        themeChoice.append("Тёмная", null);
        themeChoice.setSelectedIndex(themeMode, true);
        final ChoiceGroup textChoice = new ChoiceGroup("Размер текста публикаций", Choice.POPUP);
        textChoice.append("Маленький", null);
        textChoice.append("Средний", null);
        textChoice.append("Крупный", null);
        textChoice.setSelectedIndex(textSizeMode, true);
        final ChoiceGroup qualityChoice = new ChoiceGroup("Качество фотографий", Choice.POPUP);
        qualityChoice.append("Экономное — 120 px", null);
        qualityChoice.append("Обычное — 180 px", null);
        qualityChoice.append("Высокое — 220 px", null);
        qualityChoice.setSelectedIndex(imageQuality, true);
        settings.append(themeChoice);
        settings.append(textChoice);
        settings.append(qualityChoice);
        final ChoiceGroup accentChoice = new ChoiceGroup("Акцентный цвет", Choice.POPUP);
        accentChoice.append("Синий", null); accentChoice.append("Бирюзовый", null);
        accentChoice.append("Фиолетовый", null); accentChoice.append("Зелёный", null);
        accentChoice.setSelectedIndex(accentMode, true);
        final ChoiceGroup cardChoice = new ChoiceGroup("Стиль карточек", Choice.POPUP);
        cardChoice.append("Скруглённые", null); cardChoice.append("Плоские", null);
        cardChoice.append("С рамкой", null); cardChoice.setSelectedIndex(cardStyle, true);
        final ChoiceGroup controlChoice = new ChoiceGroup("Размер элементов", Choice.POPUP);
        controlChoice.append("Компактный", null); controlChoice.append("Обычный", null);
        controlChoice.append("Крупный", null); controlChoice.setSelectedIndex(controlScale, true);
        final ChoiceGroup surfaceChoice = new ChoiceGroup("Фон карточек", Choice.POPUP);
        surfaceChoice.append("Мягкий", null); surfaceChoice.append("Контрастный", null);
        surfaceChoice.setSelectedIndex(surfaceMode, true);
        final ChoiceGroup cacheChoice = new ChoiceGroup("Постоянный кэш ленты (RMS)", Choice.MULTIPLE);
        cacheChoice.append("Сохранять ленту в памяти телефона", null);
        cacheChoice.setSelectedIndex(0, cacheEnabled);
        settings.append(accentChoice); settings.append(cardChoice);
        settings.append(controlChoice); settings.append(surfaceChoice);
        settings.append(cacheChoice);
        settings.append("Кэш хранится в RMS телефона без фиксированного лимита приложения; данные разбиваются на части. Фактический предел зависит от свободной памяти телефона.");
        settings.append("Очистка кэша удаляет сохранённые данные ленты.");
        settings.append("Прозрачность заменена мягким/контрастным фоном: MIDP CustomItem не поддерживает alpha.");
        final Command save = new Command("Сохранить", Command.OK, 1);
        final Command clearCache = new Command("Очистить кэш", Command.SCREEN, 2);
        final Command change = new Command("Сменить токен", Command.SCREEN, 3);
        final Command back = new Command("Назад", Command.BACK, 4);
        settings.addCommand(save);
        settings.addCommand(clearCache);
        settings.addCommand(change);
        settings.addCommand(back);
        settings.setCommandListener(new CommandListener() {
            public void commandAction(Command c, Displayable d) {
                if (c == save) {
                    int p = postCount.getSelectedIndex();
                    feedPostCount = p == 0 ? 5 : (p == 2 ? 20 : 10);
                    int f = photoCount.getSelectedIndex();
                    feedPhotoLimit = f == 0 ? 0 : (f == 1 ? 1 : 2);
                    themeMode = themeChoice.getSelectedIndex();
                    textSizeMode = textChoice.getSelectedIndex();
                    imageQuality = qualityChoice.getSelectedIndex();
                    accentMode = accentChoice.getSelectedIndex();
                    cardStyle = cardChoice.getSelectedIndex();
                    controlScale = controlChoice.getSelectedIndex();
                    surfaceMode = surfaceChoice.getSelectedIndex();
                    cacheEnabled = cacheChoice.isSelected(0);
                    if (savePreferences()) {
                        showText("Настройки сохранены.\\nПубликаций: " + feedPostCount +
                            "\\nФото на публикацию: " + feedPhotoLimit +
                            "\\nТема: " + themeChoice.getString(themeMode) +
                            "\\nРазмер текста: " + textChoice.getString(textSizeMode) +
                            "\\nКачество фото: " + qualityChoice.getString(imageQuality) +
                            "\\nАкцент: " + accentChoice.getString(accentMode) +
                            "\\nКарточки: " + cardChoice.getString(cardStyle) +
                            "\\nЭлементы: " + controlChoice.getString(controlScale));
                    } else {
                        showText("Не удалось сохранить настройки.");
                    }
                } else if (c == clearCache) {
                    boolean cleared = clearNewsFeedCache();
                    showText(cleared ? "Кэш ленты очищен." : "Не удалось очистить кэш ленты.");
                } else if (c == change) {
                    token = "";
                    deleteToken();
                    showLogin();
                } else {
                    showMenu();
                }
            }
        });
        display.setCurrent(settings);
    }

    private void loadPreferences() {
        RecordStore store = null;
        try {
            store = RecordStore.openRecordStore(PREF_STORE, true);
            if (store.getNumRecords() > 0) {
                String value = new String(store.getRecord(1), "UTF-8");
                int comma = value.indexOf(',');
                if (comma > 0) {
                    int posts = Integer.parseInt(value.substring(0, comma));
                    int photos = Integer.parseInt(value.substring(comma + 1));
                    if (posts == 5 || posts == 10 || posts == 20) feedPostCount = posts;
                    if (photos >= 0 && photos <= 2) feedPhotoLimit = photos;
                    int second = value.indexOf(',', comma + 1);
                    if (second > comma) {
                        themeMode = parsePreference(value.substring(comma + 1, second), 0, 2, 0);
                        int third = value.indexOf(',', second + 1);
                        if (third > second) {
                            textSizeMode = parsePreference(value.substring(second + 1, third), 0, 2, 0);
                            int fourth = value.indexOf(',', third + 1);
                            if (fourth > third) {
                                imageQuality = parsePreference(value.substring(third + 1, fourth), 0, 2, 1);
                                int fifth = value.indexOf(',', fourth + 1);
                                if (fifth > fourth) {
                                    accentMode = parsePreference(value.substring(fourth + 1, fifth), 0, 3, 0);
                                    int sixth = value.indexOf(',', fifth + 1);
                                    if (sixth > fifth) {
                                        cardStyle = parsePreference(value.substring(fifth + 1, sixth), 0, 2, 0);
                                        int seventh = value.indexOf(',', sixth + 1);
                                        if (seventh > sixth) {
                                            controlScale = parsePreference(value.substring(sixth + 1, seventh), 0, 2, 1);
                                            int eighth = value.indexOf(',', seventh + 1);
                                            if (eighth > seventh) {
                                                surfaceMode = parsePreference(value.substring(seventh + 1, eighth), 0, 1, 0);
                                                cacheEnabled = "1".equals(value.substring(eighth + 1));
                                            } else {
                                                surfaceMode = parsePreference(value.substring(seventh + 1), 0, 1, 0);
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception ignored) {
        } finally {
            try { if (store != null) store.closeRecordStore(); } catch (Exception ignored) { }
        }
    }

    private int parsePreference(String value, int min, int max, int fallback) {
        try {
            int parsed = Integer.parseInt(value);
            return parsed >= min && parsed <= max ? parsed : fallback;
        } catch (Exception ignored) {
            return fallback;
        }
    }

    private boolean savePreferences() {
        RecordStore store = null;
        try {
            store = RecordStore.openRecordStore(PREF_STORE, true);
            byte[] data = (feedPostCount + "," + feedPhotoLimit + "," + themeMode +
                "," + textSizeMode + "," + imageQuality + "," + accentMode + "," +
                cardStyle + "," + controlScale + "," + surfaceMode + "," +
                (cacheEnabled ? "1" : "0")).getBytes("UTF-8");
            if (store.getNumRecords() > 0) store.setRecord(1, data, 0, data.length);
            else store.addRecord(data, 0, data.length);
            return true;
        } catch (Exception e) {
            return false;
        } finally {
            try { if (store != null) store.closeRecordStore(); } catch (Exception ignored) { }
        }
    }

    private void deleteToken() {
        try { RecordStore.deleteRecordStore(STORE); } catch (Exception ignored) { }
    }

    private void sendMessage(final String peer, final String body, final int randomId) {
        showText("Отправляю сообщение...");
        Thread worker = new Thread(new Runnable() {
            public void run() {
                HttpConnection con = null;
                InputStream in = null;
                try {
                    String url = API + "messages.send?access_token=" + encode(token) + "&v=" + VERSION;
                    con = (HttpConnection)Connector.open(url);
                    con.setRequestMethod(HttpConnection.POST);
                    con.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
                    con.setRequestProperty("User-Agent", "VK4ME-NEXT/0.3");
                    String bodyData = "peer_id=" + encode(peer) + "&random_id=" + randomId + "&message=" + encode(body);
                    byte[] data = bodyData.getBytes("UTF-8");
                    con.setRequestProperty("Content-Length", String.valueOf(data.length));
                    OutputStream out = con.openOutputStream();
                    out.write(data);
                    out.flush();
                    out.close();
                    int status = con.getResponseCode();
                    if (status < 200 || status >= 300) throw new IOException("HTTP " + status);
                    in = con.openInputStream();
                    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                    byte[] buffer = new byte[256];
                    int n; int total = 0;
                    while ((n = in.read(buffer)) != -1) { bytes.write(buffer, 0, n); total += n; }
                    final String response = new String(bytes.toByteArray(), "UTF-8");
                    display.callSerially(new Runnable() {
                        public void run() { showText(VKFormatter.format("messages.send", response)); }
                    });
                } catch (Exception e) {
                    final String error = e.toString();
                    display.callSerially(new Runnable() { public void run() { showText("Ошибка отправки:\n" + error); } });
                } finally {
                    try { if (in != null) in.close(); if (con != null) con.close(); } catch (Exception ignored) { }
                }
            }
        });
        worker.start();
    }
    private void showNewsFeedResult(final String json) {
        showText(newsAppendMode ? "Загружаю следующие публикации..." : "Подготавливаю ленту и фотографии...");
        Thread worker = new Thread(new Runnable() {
            public void run() {
                final Vector titles = new Vector();
                final Vector bodies = new Vector();
                final Vector photoLists = new Vector();
                final Vector videoThumbLists = new Vector();
                final Vector videoTargetLists = new Vector();
                final Vector audioLabelLists = new Vector();
                final Vector audioUrlLists = new Vector();
                final Vector audioRefLists = new Vector();
                final Vector avatarUrls = new Vector();
                final Vector postIds = new Vector();
                final Vector ownerIds = new Vector();
                try {
                    Hashtable root = VKJson.asObject(VKJson.parse(json));
                    Hashtable response = VKJson.getObject(root, "response");
                    Vector posts = VKJson.getArray(response, "items");
                    Vector profiles = VKJson.getArray(response, "profiles");
                    Vector groups = VKJson.getArray(response, "groups");
                    int photoBudget = feedPhotoLimit * feedPostCount;
                    int postLimit = posts.size();
                    if (postLimit > feedPostCount) postLimit = feedPostCount;
                    totalFeedPosts += postLimit;
                    pushStatValue(recentActivity, postLimit);

                    for (int i = 0; i < postLimit; i++) {
                        Hashtable post = VKJson.asObject(posts.elementAt(i));
                        String author = feedAuthor(post, profiles, groups);
                        postIds.addElement(VKJson.getString(post, "id"));
                        String feedOwner = VKJson.getString(post, "owner_id");
                        if (feedOwner.length() == 0) feedOwner = VKJson.getString(post, "source_id");
                        ownerIds.addElement(feedOwner);
                        String date = VKJson.getString(post, "date");
                        String text = VKJson.getString(post, "text");
                        StringBuffer body = new StringBuffer();
                        body.append(author).append("\n");
                        if (date.length() > 0) body.append(date).append("\n");
                        body.append("--------------------------------\n");
                        if (text.length() > 0) body.append(text);
                        else body.append("[публикация без текста]");
                        Hashtable likes = VKJson.getObject(post, "likes");
                        String count = VKJson.getString(likes, "count");
                        if (count.length() > 0) body.append("\n\n♥ ").append(count);
                        Hashtable comments = VKJson.getObject(post, "comments");
                        count = VKJson.getString(comments, "count");
                        if (count.length() > 0) body.append("   Комментарии: ").append(count);
                        Hashtable reposts = VKJson.getObject(post, "reposts");
                        count = VKJson.getString(reposts, "count");
                        if (count.length() > 0) body.append("   Репосты: ").append(count);
                        titles.addElement("Запись " + (i + 1));
                        bodies.addElement(body.toString());
                        avatarUrls.addElement(feedAvatarUrl(post, profiles, groups));

                        Vector urls = new Vector();
                        collectFeedPhotoUrls(post, urls, 0);
                        while (urls.size() > photoBudget) urls.removeElementAt(urls.size() - 1);
                        photoBudget -= urls.size();
                        photoLists.addElement(urls);
                        Vector vt = new Vector(); Vector vu = new Vector();
                        collectFeedVideoData(post, vt, vu, 0);
                        videoThumbLists.addElement(vt); videoTargetLists.addElement(vu);
                        Vector al = new Vector(); Vector au = new Vector(); Vector ar = new Vector(); collectFeedAudioData(post, al, au, ar, 0);
                        audioLabelLists.addElement(al); audioUrlLists.addElement(au); audioRefLists.addElement(ar);
                    }

                    for (int i = 0; i < audioUrlLists.size(); i++) {
                        Vector urls = (Vector)audioUrlLists.elementAt(i);
                        Vector refs = (Vector)audioRefLists.elementAt(i);
                        for (int j = 0; j < urls.size() && j < refs.size(); j++) {
                            if (((String)urls.elementAt(j)).length() == 0) {
                                String resolved = resolveFeedAudioUrl((String)refs.elementAt(j));
                                if (resolved.length() > 0) urls.setElementAt(resolved, j);
                            }
                        }
                    }
                    Vector loadedVideoThumbs = new Vector();
                    for (int i = 0; i < videoThumbLists.size(); i++) {
                        Vector vt = (Vector)videoThumbLists.elementAt(i); Vector vi = new Vector();
                        for (int j = 0; j < vt.size(); j++) { Image im = downloadFeedImage((String)vt.elementAt(j)); if (im != null) vi.addElement(im); }
                        loadedVideoThumbs.addElement(vi);
                    }

                    final Vector finalVideoThumbs = loadedVideoThumbs;
                    display.callSerially(new Runnable() {
                        public void run() {
                            if (!newsAppendMode || newsForm == null) {
                                newsForm = new Form("Новости VK");
                                appendVKHeader(newsForm, "Новости");
                                feedPhotoImages.removeAllElements(); feedVideoThumbImages.removeAllElements(); feedVideoTargetUrls.removeAllElements();
                            }
                            newsForm.append(new StringItem(null, newsAppendMode ? "↓ Новые публикации загружены" : "Лента новостей"));
                            new FeedBatchAppender(newsForm, bodies, photoLists,
                                audioLabelLists, audioUrlLists, finalVideoThumbs,
                                videoTargetLists, true, newsAppendMode, postIds, ownerIds).run();
                            newsRequestInProgress = false;
                        }
                    });
                } catch (Exception e) {
                    newsRequestInProgress = false;
                    final String error = e.toString();
                    display.callSerially(new Runnable() {
                        public void run() {
                            showText("Не удалось построить ленту: " + error);
                        }
                    });
                }
            }
        });
        worker.start();
    }

    private String feedAuthor(Hashtable post, Vector profiles, Vector groups) {
        String source = VKJson.getString(post, "source_id");
        if (source.length() == 0) source = VKJson.getString(post, "owner_id");
        if (source.length() == 0) return "VK";
        for (int i = 0; i < profiles.size(); i++) {
            Hashtable user = VKJson.asObject(profiles.elementAt(i));
            if (source.equals(VKJson.getString(user, "id"))) {
                return VKJson.getString(user, "first_name") + " " + VKJson.getString(user, "last_name");
            }
        }
        for (int i = 0; i < groups.size(); i++) {
            Hashtable group = VKJson.asObject(groups.elementAt(i));
            String id = VKJson.getString(group, "id");
            if (id.length() > 0 && source.equals("-" + id)) return VKJson.getString(group, "name");
        }
        return "Автор ID " + source;
    }


    private void collectFeedAudioData(Hashtable post, Vector labels, Vector urls, Vector refs, int depth) {
        if (post == null || depth > 2 || labels.size() >= 4) return;
        Vector attachments = VKJson.getArray(post, "attachments");
        for (int i = 0; i < attachments.size() && labels.size() < 4; i++) {
            Hashtable attachment = VKJson.asObject(attachments.elementAt(i));
            if (!"audio".equals(VKJson.getString(attachment, "type"))) continue;
            Hashtable audio = VKJson.getObject(attachment, "audio");
            String artist = VKJson.getString(audio, "artist");
            String title = VKJson.getString(audio, "title");
            String label = artist.length() > 0 ? artist : "Неизвестный исполнитель";
            label += title.length() > 0 ? " — " + title : " — аудиозапись";
            labels.addElement(label);
            urls.addElement(VKJson.getString(audio, "url"));
            String ownerId = VKJson.getString(audio, "owner_id");
            String audioId = VKJson.getString(audio, "id");
            refs.addElement(ownerId.length() > 0 && audioId.length() > 0 ? ownerId + "_" + audioId : "");
        }
        Vector copies = VKJson.getArray(post, "copy_history");
        for (int i = 0; i < copies.size() && labels.size() < 4; i++)
            collectFeedAudioData(VKJson.asObject(copies.elementAt(i)), labels, urls, refs, depth + 1);
    }


    private String resolveFeedAudioUrl(String audioRef) {
        if (audioRef == null || audioRef.length() == 0 || token == null || token.length() == 0) return "";
        HttpConnection con = null;
        InputStream in = null;
        try {
            String requestUrl = API + "audio.getById?audios=" + encode(audioRef) +
                "&access_token=" + encode(token) + "&v=" + VERSION;
            con = (HttpConnection)Connector.open(requestUrl);
            con.setRequestMethod(HttpConnection.GET);
            con.setRequestProperty("User-Agent", "VK4ME-NEXT/0.4");
            if (con.getResponseCode() != HttpConnection.HTTP_OK) return "";
            in = con.openInputStream();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[512];
            int count;
            while ((count = in.read(buffer)) != -1 && out.size() < 65536) out.write(buffer, 0, count);
            Hashtable root = VKJson.asObject(VKJson.parse(new String(out.toByteArray(), "UTF-8")));
            if (VKJson.getObject(root, "error").size() > 0) return "";
            Vector response = VKJson.getArray(root, "response");
            if (response.size() == 0) return "";
            Hashtable audio = VKJson.asObject(response.elementAt(0));
            String url = VKJson.getString(audio, "url");
            if (url.startsWith("https://") || url.startsWith("http://")) return url;
        } catch (Exception ignored) {
        } finally {
            try { if (in != null) in.close(); } catch (Exception ignored) { }
            try { if (con != null) con.close(); } catch (Exception ignored) { }
        }
        return "";
    }

    private void appendFeedAudio(Form target, Vector labels, Vector urls) {
        for (int i = 0; i < labels.size(); i++) {
            String label = (String)labels.elementAt(i);
            String url = (String)urls.elementAt(i);
            StringItem item = new StringItem("♫ Музыка", label + (url.length() > 0 ? "\n▶ Доступно воспроизведение" : "\nСсылка недоступна через VK API"));
            if (url.length() > 0) {
                feedAudioItems.addElement(item); feedAudioUrls.addElement(url);
                item.setDefaultCommand(feedAudioOpenCommand); item.setItemCommandListener(this);
            }
            target.append(item);
        }
    }

    private void collectFeedPhotoUrls(Hashtable post, Vector urls, int depth) {
        if (post == null || depth > 2 || urls.size() >= 2) return;
        Vector attachments = VKJson.getArray(post, "attachments");
        for (int i = 0; i < attachments.size() && urls.size() < 2; i++) {
            Hashtable attachment = VKJson.asObject(attachments.elementAt(i));
            if (!"photo".equals(VKJson.getString(attachment, "type"))) continue;
            Hashtable photo = VKJson.getObject(attachment, "photo");
            String photoUrl = feedPhotoUrl(VKJson.getArray(photo, "sizes"));
            if (photoUrl.length() > 0 && !urls.contains(photoUrl)) {
                urls.addElement(photoUrl);
            }
        }
        Vector copies = VKJson.getArray(post, "copy_history");
        for (int i = 0; i < copies.size() && urls.size() < 2; i++) {
            collectFeedPhotoUrls(VKJson.asObject(copies.elementAt(i)), urls, depth + 1);
        }
    }

    private void collectFeedVideoData(Hashtable post, Vector thumbs, Vector targets, int depth) {
        if (post == null || depth > 2 || thumbs.size() > 0) return;
        Vector at = VKJson.getArray(post, "attachments");
        for (int i = 0; i < at.size() && thumbs.size() == 0; i++) {
            Hashtable a = VKJson.asObject(at.elementAt(i));
            if (!"video".equals(VKJson.getString(a, "type"))) continue;
            Hashtable v = VKJson.getObject(a, "video");
            Vector sizes = VKJson.getArray(v, "image"); if (sizes.size() == 0) sizes = VKJson.getArray(v, "first_frame");
            String thumb = feedPhotoUrl(sizes); if (thumb.length() == 0) continue;
            String target = chooseNokiaVideoStream(VKJson.getObject(v, "files"));
            if (target.length() == 0) target = VKJson.getString(v, "player");
            if (target.length() == 0) { String owner = VKJson.getString(v, "owner_id"); String id = VKJson.getString(v, "id"); if (owner.length() > 0 && id.length() > 0) target = "https://vk.com/video" + owner + "_" + id; }
            thumbs.addElement(thumb); targets.addElement(target);
        }
        Vector copies = VKJson.getArray(post, "copy_history");
        for (int i = 0; i < copies.size() && thumbs.size() == 0; i++) collectFeedVideoData(VKJson.asObject(copies.elementAt(i)), thumbs, targets, depth + 1);
    }

    private String feedPhotoUrl(Vector sizes) {
        String tiny = "";
        String compactP = "";
        String compactQ = "";
        String fallback = "";
        for (int i = 0; i < sizes.size(); i++) {
            Hashtable size = VKJson.asObject(sizes.elementAt(i));
            String type = VKJson.getString(size, "type");
            String url = VKJson.getString(size, "url");
            if (url.length() == 0) continue;
            if (fallback.length() == 0) fallback = url;
            if ("s".equals(type) || "m".equals(type)) tiny = url;
            if ("p".equals(type)) compactP = url;
            if ("q".equals(type)) compactQ = url;
        }
        if (compactQ.length() > 0) return compactQ;
        if (compactP.length() > 0) return compactP;
        if (tiny.length() > 0) return tiny;
        return fallback;
    }

    private String feedAvatarUrl(Hashtable post, Vector profiles, Vector groups) {
        String source = VKJson.getString(post, "source_id");
        if (source.length() == 0) source = VKJson.getString(post, "owner_id");
        for (int i = 0; i < profiles.size(); i++) {
            Hashtable user = VKJson.asObject(profiles.elementAt(i));
            if (source.equals(VKJson.getString(user, "id"))) {
                String url = VKJson.getString(user, "photo_100");
                if (url.length() == 0) url = VKJson.getString(user, "photo_50");
                return url;
            }
        }
        for (int i = 0; i < groups.size(); i++) {
            Hashtable group = VKJson.asObject(groups.elementAt(i));
            if (source.equals("-" + VKJson.getString(group, "id"))) {
                String url = VKJson.getString(group, "photo_100");
                if (url.length() == 0) url = VKJson.getString(group, "photo_50");
                return url;
            }
        }
        return "";
    }

    private Image downloadFeedImage(String url) {
        HttpConnection con = null;
        InputStream in = null;
        try {
            byte[] data = downloadBytesWithRetry(url, "Фото в ленте");
            if (data.length == 0) return null;
            Image decoded = Image.createImage(data, 0, data.length);
            int maxImageSide = imageQuality == 0 ? 120 : (imageQuality == 1 ? 180 : 220);
            return scaleFeedImage(decoded, maxImageSide, maxImageSide);
        } catch (Exception e) {
            return null;
        } finally {
            try { if (in != null) in.close(); } catch (Exception ignored) { }
            try { if (con != null) con.close(); } catch (Exception ignored) { }
        }
    }

    private Image scaleFeedImage(Image source, int maxWidth, int maxHeight) {
        if (source == null) return null;
        int sourceWidth = source.getWidth();
        int sourceHeight = source.getHeight();
        if (sourceWidth <= maxWidth && sourceHeight <= maxHeight) return source;
        float sx = (float)maxWidth / (float)sourceWidth;
        float sy = (float)maxHeight / (float)sourceHeight;
        float scale = sx < sy ? sx : sy;
        int width = Math.max(1, (int)(sourceWidth * scale));
        int height = Math.max(1, (int)(sourceHeight * scale));
        int[] pixels = new int[width * height];
        int[] line = new int[sourceWidth];
        for (int y = 0; y < height; y++) {
            int sourceY = (y * sourceHeight) / height;
            source.getRGB(line, 0, sourceWidth, 0, sourceY, sourceWidth, 1);
            for (int x = 0; x < width; x++) pixels[y * width + x] = line[(x * sourceWidth) / width];
        }
        return Image.createRGBImage(pixels, width, height, true);
    }

    private String limitFeedText(String value, int max) {
        if (value == null) return "";
        if (value.length() <= max) return value;
        return value.substring(0, max) + "...";
    }

    private void openNewsFeedFromCache() {
        if (newsRequestInProgress) return;
        newsAppendMode = false;
        String cached = cacheEnabled ? loadNewsFeedCache() : null;
        if (cached != null && cached.length() > 0) {
            currentMethod = "newsfeed.get?filters=post&count=" + feedPostCount + "&extended=1";
            try {
                Hashtable root = VKJson.asObject(VKJson.parse(cached));
                Hashtable response = VKJson.getObject(root, "response");
                newsNextFrom = VKJson.getString(response, "next_from");
            } catch (Exception ignored) { newsNextFrom = ""; }
            showNewsFeedResult(cached);
        } else {
            newsNextFrom = "";
            requestNews("newsfeed.get?filters=post&count=" + feedPostCount + "&extended=1");
        }
    }

    private void saveNewsFeedCache(String json) {
        RecordStore store = null;
        try {
            Hashtable root = VKJson.asObject(VKJson.parse(json));
            Hashtable error = VKJson.getObject(root, "error");
            Hashtable response = VKJson.getObject(root, "response");
            if (error.size() > 0 || response.size() == 0) return;
            byte[] data = json.getBytes("UTF-8");
            if (data.length == 0) return;
            int chunks = (data.length + FEED_CACHE_CHUNK_BYTES - 1) / FEED_CACHE_CHUNK_BYTES;
            store = RecordStore.openRecordStore(FEED_CACHE_STORE, true);
            int[] recordIds = new int[chunks];
            RecordEnumeration existing = store.enumerateRecords(null, null, false);
            int highestId = 0;
            while (existing.hasNextElement()) {
                int id = existing.nextRecordId();
                if (id > highestId) highestId = id;
            }
            existing.destroy();
            for (int n = 0; n < chunks; n++) {
                int offset = n * FEED_CACHE_CHUNK_BYTES;
                int count = data.length - offset;
                if (count > FEED_CACHE_CHUNK_BYTES) count = FEED_CACHE_CHUNK_BYTES;
                int id = n + 2;
                if (id <= highestId) {
                    try {
                        store.setRecord(id, data, offset, count);
                    } catch (Exception missingRecord) {
                        id = store.addRecord(data, offset, count);
                    }
                } else {
                    id = store.addRecord(data, offset, count);
                }
                recordIds[n] = id;
            }
            byte[] meta = (String.valueOf(token.hashCode()) + "," + chunks)
                .getBytes("UTF-8");
            try { store.setRecord(1, meta, 0, meta.length); }
            catch (Exception missingMeta) { store.addRecord(meta, 0, meta.length); }
            RecordEnumeration all = store.enumerateRecords(null, null, false);
            while (all.hasNextElement()) {
                int id = all.nextRecordId();
                boolean keep = id == 1;
                for (int n = 0; n < recordIds.length && !keep; n++) {
                    if (recordIds[n] == id) keep = true;
                }
                if (!keep) {
                    try { store.deleteRecord(id); } catch (Exception ignored) { }
                }
            }
            all.destroy();
        } catch (Exception ignored) {
        } finally {
            try { if (store != null) store.closeRecordStore(); } catch (Exception ignored) { }
        }
    }

    private String loadNewsFeedCache() {
        RecordStore store = null;
        try {
            store = RecordStore.openRecordStore(FEED_CACHE_STORE, false);
            if (store.getNumRecords() < 2) return null;
            String meta = new String(store.getRecord(1), "UTF-8");
            int comma = meta.indexOf(',');
            if (comma < 1) return null;
            if (!meta.substring(0, comma).equals(String.valueOf(token.hashCode()))) return null;
            int chunks = Integer.parseInt(meta.substring(comma + 1));
            if (chunks < 1 || store.getNumRecords() < chunks + 1) return null;
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            for (int n = 0; n < chunks; n++) {
                byte[] part = store.getRecord(n + 2);
                output.write(part, 0, part.length);
            }
            return new String(output.toByteArray(), "UTF-8");
        } catch (Exception ignored) {
            return null;
        } finally {
            try { if (store != null) store.closeRecordStore(); } catch (Exception ignored) { }
        }
    }

    private boolean clearNewsFeedCache() {
        try {
            try { RecordStore.deleteRecordStore(FEED_CACHE_STORE); } catch (Exception ignored) { }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void requestNews(final String method) {
        if (newsRequestInProgress) return;
        newsRequestInProgress = true;
        currentMethod = method;
        showText("Загружаю ленту VK...");
        Thread worker = new Thread(new Runnable() {
            public void run() {
                HttpConnection con = null;
                InputStream in = null;
                try {
                    String url = API + method + "&access_token=" +
                        encode(token) + "&v=" + VERSION;
                    byte[] responseData = downloadBytesWithRetry(url, "Лента VK");
                    final String result = new String(responseData, "UTF-8");
                    if (!newsAppendMode && cacheEnabled) saveNewsFeedCache(result);
                    display.callSerially(new Runnable() {
                        public void run() {
                            try {
                                Hashtable root = VKJson.asObject(VKJson.parse(result));
                                Hashtable response = VKJson.getObject(root, "response");
                                newsNextFrom = VKJson.getString(response, "next_from");
                            } catch (Exception ignored) {
                                newsNextFrom = "";
                            }
                            showNewsFeedResult(result);
                        }
                    });
                } catch (Exception e) {
                    final String error = e.toString();
                    final String retryMethod;
                    retryMethod = null;
                    newsRequestInProgress = false;
                    display.callSerially(new Runnable() {
                        public void run() {
                            if (retryMethod != null) {
                                requestNews(retryMethod);
                            } else {
                                newsNextFrom = "";
                                showText("Ошибка загрузки новостей:\\n" + error);
                            }
                        }
                    });
                } finally {
                    try {
                        if (in != null) in.close();
                        if (con != null) con.close();
                    } catch (Exception ignored) { }
                }
            }
        });
        worker.start();
    }

    private void request(final String method) {
        currentMethod = method;
        showText("Подключение к VK...\nЗагрузка...");

        Thread worker = new Thread(new Runnable() {
            public void run() {
                HttpConnection con = null;
                InputStream in = null;

                try {
                    String url = API + method
                        + "&access_token=" + encode(token)
                        + "&v=" + VERSION;

                    byte[] responseData = downloadBytesWithRetry(url, "Запрос VK");
                    final String result = new String(responseData, "UTF-8");

                    display.callSerially(new Runnable() {
                        public void run() {
                            if (method.indexOf("photos.getAlbums") == 0) {
                                showAlbumList(result);
                            } else if (method.indexOf("likes.add") == 0) {
                                showActionResult(result, "Лайк поставлен.");
                            } else if (method.indexOf("wall.createComment") == 0) {
                                showActionResult(result, "Комментарий опубликован.");
                            } else if (method.indexOf("wall.post") == 0) {
                                showActionResult(result, "Запись опубликована.");
                                if (ownProfileView && currentProfileId.length() > 0) request("wall.get?owner_id=" + encode(currentProfileId) + "&count=20&filter=owner");
                            } else if (method.indexOf("friends.add") == 0) {
                                showActionResult(result, "Заявка в друзья отправлена.");
                            } else if (method.indexOf("users.get") == 0) {
                                showProfile(result);
                            } else if (method.indexOf("users.search") == 0) {
                                showUserSearchResults(result);
                            } else if (method.indexOf("friends.get") == 0) {
                                showFriendResults(result);
                            } else if (method.indexOf("messages.getConversations") == 0) {
                                showConversations(result);
                            } else if (method.indexOf("messages.getHistory") == 0) {
                                showText(formatMessageHistory(result));
                            } else if (method.indexOf("video.get") == 0) {
                                showVideoResults(result);
                            } else if (method.indexOf("audio.get") == 0) {
                                showMusicResults(result);
                            } else if (method.indexOf("groups.get") == 0 || method.indexOf("groups.search") == 0) {
                                showGroupResults(result, method);
                            } else if (method.indexOf("wall.getComments") == 0) {
                                showWallComments(result);
                            } else if (method.indexOf("wall.get?owner_id=") == 0 && method.indexOf("owner_id=-") < 0) {
                                showProfileWall(result);
                            } else if (method.indexOf("wall.get?owner_id=-") == 0) {
                                showGroupWall(result);
                            } else {
                                showText(VKFormatter.format(method, result));
                            }
                        }
                    });

                } catch (Exception e) {
                    final String error = e.toString();

                    display.callSerially(new Runnable() {
                        public void run() {
                            showText("Ошибка:\n" + error);
                        }
                    });

                } finally {
                    try {
                        if (in != null) in.close();
                        if (con != null) con.close();
                    } catch (Exception ignored) {
                    }
                }
            }
        });

        worker.start();
    }

    private void showActionResult(String json, String successMessage) {
        try {
            Hashtable root = VKJson.asObject(VKJson.parse(json));
            Hashtable error = VKJson.getObject(root, "error");
            if (error.size() > 0) {
                showText(VKFormatter.format(currentMethod, json));
            } else {
                showText(successMessage);
            }
        } catch (Exception e) {
            showText("Ответ VK получен, но не удалось его разобрать: " + e.toString());
        }
    }

    private void showText(String text) {
        viewer = new TextBox(
            "VK4ME NEXT 2.0",
            text,
            12000,
            TextField.ANY);

        backCommand = new Command(
            "Назад", Command.BACK, 1);

        viewer.addCommand(backCommand);
        if (currentMethod != null) viewer.addCommand(refreshCommand);
        if (currentMethod != null && currentMethod.indexOf("messages.getHistory") == 0 && currentDialogPeer.length() > 0) viewer.addCommand(replyCommand);
        if (currentMethod != null && currentMethod.indexOf("newsfeed.get") == 0 && newsNextFrom.length() > 0) viewer.addCommand(newsNextCommand);
        if (pagedMethod != null && currentMethod != null && (currentMethod.indexOf("friends.get") == 0 || currentMethod.indexOf("photos.get") == 0)) viewer.addCommand(nextPageCommand);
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

                if ((b >= 65 && b <= 90) ||
                    (b >= 97 && b <= 122) ||
                    (b >= 48 && b <= 57) ||
                    b == 45 || b == 46 ||
                    b == 95 || b == 126) {
                    result.append((char)b);
                } else {
                    result.append('%');
                    result.append(hex.charAt(b >> 4));
                    result.append(hex.charAt(b & 15));
                }
            }

            return result.toString();

        } catch (Exception e) {
            return value;
        }
    }

    private String loadToken() {
        RecordStore store = null;

        try {
            store = RecordStore.openRecordStore(
                STORE, true);

            if (store.getNumRecords() > 0) {
                return new String(
                    store.getRecord(1), "UTF-8");
            }
        } catch (Exception e) {
        } finally {
            try {
                if (store != null) {
                    store.closeRecordStore();
                }
            } catch (Exception ignored) {
            }
        }

        return "";
    }

    private boolean saveToken(String value) {
        RecordStore store = null;

        try {
            store = RecordStore.openRecordStore(
                STORE, true);

            byte[] data = value.getBytes("UTF-8");

            if (store.getNumRecords() > 0) {
                store.setRecord(
                    1, data, 0, data.length);
            } else {
                store.addRecord(
                    data, 0, data.length);
            }

            return true;

        } catch (Exception e) {
            return false;

        } finally {
            try {
                if (store != null) {
                    store.closeRecordStore();
                }
            } catch (Exception ignored) {
            }
        }
    }

    public void pauseApp() {
        // Keep the MMAPI music player alive when the MIDlet is backgrounded.
        // Do not stop or close music here; Symbian decides whether background audio is permitted.
    }

    public void destroyApp(boolean unconditional) {
        closeMusicPlayer();
        releaseVoiceRecorder();
    }
}
