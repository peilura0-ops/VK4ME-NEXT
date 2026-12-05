public final class VKIDCapabilities {

    private VKIDCapabilities() {
    }

    private static boolean classAvailable(String name) {
        try {
            Class.forName(name);
            return true;
        } catch (Throwable e) {
            return false;
        }
    }

    private static String yesNo(boolean value) {
        return value ? "НАЙДЕН" : "НЕ НАЙДЕН";
    }

    public static String report() {
        StringBuffer out = new StringBuffer();

        out.append("ПРОВЕРКА ПЛАТФОРМЫ\n\n");
        out.append("Цель: прямой вход VK ID без сервера-посредника.\n\n");

        out.append("SATSA MessageDigest: ");
        out.append(yesNo(classAvailable(
            "java.security.MessageDigest")));
        out.append("\n");

        out.append("SecureRandom: ");
        out.append(yesNo(classAvailable(
            "java.security.SecureRandom")));
        out.append("\n");

        out.append("Java Content Handler (JSR-211): ");
        out.append(yesNo(classAvailable(
            "javax.microedition.content.Registry")));
        out.append("\n\n");

        try {
            out.append("Платформа: ");
            out.append(System.getProperty("microedition.platform"));
            out.append("\n");
        } catch (Throwable e) {
            out.append("Платформа: неизвестна\n");
        }

        try {
            out.append("Конфигурация: ");
            out.append(System.getProperty("microedition.configuration"));
            out.append("\n");
        } catch (Throwable e) {
        }

        try {
            out.append("Профиль: ");
            out.append(System.getProperty("microedition.profiles"));
            out.append("\n");
        } catch (Throwable e) {
        }

        out.append("\nВажно: это проверка наличия API-классов, ");
        out.append("а не проверка успешного входа.\n");
        out.append("Пришли весь этот результат — по нему выберем ");
        out.append("реализацию PKCE и возврата из браузера.");

        return out.toString();
    }
}
