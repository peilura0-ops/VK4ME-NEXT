public final class VKIDCapabilities {
    private VKIDCapabilities() {}
    private static boolean classAvailable(String name) {
        try { Class.forName(name); return true; }
        catch (Throwable e) { return false; }
    }
    private static String yesNo(boolean value) {
        return value ? "НАЙДЕН" : "НЕ НАЙДЕН";
    }
    private static void add(StringBuffer out, String label, String name) {
        out.append(label); out.append(": ");
        out.append(yesNo(classAvailable(name))); out.append("\n");
    }
    public static String report() {
        StringBuffer out = new StringBuffer();
        out.append("ПРОВЕРКА КРИПТОГРАФИИ\n\n");
        add(out, "MessageDigest", "java.security.MessageDigest");
        add(out, "SecureRandom", "java.security.SecureRandom");
        add(out, "Signature", "java.security.Signature");
        add(out, "KeyPairGenerator", "java.security.KeyPairGenerator");
        add(out, "SATSA CMS service",
            "javax.microedition.securityservice.CMSMessageSignatureService");
        add(out, "Cipher", "javax.crypto.Cipher");
        add(out, "Content Handler JSR-211",
            "javax.microedition.content.Registry");
        out.append("\nПРОВЕРКА СРЕДЫ\n\n");
        try { out.append("Платформа: "); out.append(System.getProperty("microedition.platform")); out.append("\n"); }
        catch (Throwable e) { out.append("Платформа: неизвестна\n"); }
        try { out.append("Конфигурация: "); out.append(System.getProperty("microedition.configuration")); out.append("\n"); }
        catch (Throwable e) {}
        try { out.append("Профиль: "); out.append(System.getProperty("microedition.profiles")); out.append("\n"); }
        catch (Throwable e) {}
        out.append("\nНаличие класса не доказывает его работоспособность.\n");
        out.append("SecureRandom не найден: слабый Random не использовать.\n");
        out.append("Проверка браузера находится в отдельном пункте меню.");
        return out.toString();
    }
}