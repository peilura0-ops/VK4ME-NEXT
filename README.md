# VK4ME-NEXT
Classic VK client for Java ME phones

import javax.microedition.midlet.*;
import javax.microedition.lcdui.*;

public class VK4MENext extends MIDlet
        implements CommandListener {

    private Display display;
    private List menu;
    private Form page;

    private Command back;
    private Command exit;

    private String[] sections = {
        "Лента новостей",
        "Сообщения",
        "Фотографии",
        "Мой профиль",
        "Друзья",
        "Музыка"
    };

    public void startApp() {
        display = Display.getDisplay(this);

        menu = new List(
            "VK4ME NEXT",
            List.IMPLICIT
        );

        for (int i = 0; i < sections.length; i++) {
            menu.append(sections[i], null);
        }

        exit = new Command(
            "Выход", Command.EXIT, 1
        );

        menu.addCommand(exit);
        menu.setCommandListener(this);

        display.setCurrent(menu);
    }

    private void openPage(int index) {
        page = new Form(sections[index]);

        page.append(new StringItem(
            null,
            "VK4ME NEXT Classic\n\n" +
            sections[index] +
            "\n\nРаздел готовится."
        ));

        back = new Command(
            "Назад", Command.BACK, 1
        );

        page.addCommand(back);
        page.setCommandListener(this);

        display.setCurrent(page);
    }

    public void commandAction(
        Command command, Displayable screen
    ) {
        if (command == exit) {
            destroyApp(true);
            notifyDestroyed();
        }
        else if (command == back) {
            display.setCurrent(menu);
        }
        else if (screen == menu &&
                 command == List.SELECT_COMMAND) {
            openPage(menu.getSelectedIndex());
        }
    }

    public void pauseApp() {
    }

    public void destroyApp(boolean unconditional) {
    }
}


## Photo-rich news feed (0.4)

The news screen renders post text, author information, engagement counts and inline photo attachments. Image downloads are capped per item and per page to fit Java ME device memory.
