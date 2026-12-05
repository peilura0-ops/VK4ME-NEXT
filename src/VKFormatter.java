import java.util.Hashtable;
import java.util.Vector;

/**
 * Converts common VK API responses into readable text for small screens.
 * Compatible with CLDC 1.1 / MIDP 2.0 (no generics).
 */
public final class VKFormatter {

    private VKFormatter() {
    }

    public static String format(String method, String json) {
        try {
            Hashtable root = VKJson.asObject(VKJson.parse(json));
            Hashtable error = VKJson.getObject(root, "error");

            if (error.size() > 0) {
                String code = VKJson.getString(error, "error_code");
                String message = VKJson.getString(error, "error_msg");
                return "ОШИБКА VK" +
                    (code.length() > 0 ? " #" + code : "") +
                    "\n\n" + message + "\n\nОтвет API:\n" +
                    limit(json, 1800);
            }

            Object response = root.get("response");
            if (response == null) {
                return "VK вернул пустой ответ.\n\n" + limit(json, 2500);
            }

            if (method.indexOf("newsfeed.get") == 0) {
                return news(response);
            }
            if (method.indexOf("messages.getConversations") == 0) {
                return conversations(response);
            }
            if (method.indexOf("messages.getHistory") == 0) {
                return history(response);
            }
            if (method.indexOf("friends.get") == 0) {
                return friends(response);
            }
            if (method.indexOf("users.get") == 0) {
                return profile(response);
            }
            if (method.indexOf("photos.get") == 0) {
                return photos(response);
            }
            if (method.indexOf("groups.get") == 0 || method.indexOf("groups.search") == 0) {
                return groups(response);
            }
            if (method.indexOf("notifications.get") == 0) {
                return notifications(response);
            }
            if (method.indexOf("wall.get") == 0) {
                return wall(response);
            }
            if (method.indexOf("wall.post") == 0) {
                Hashtable posted = VKJson.asObject(response);
                return "ЗАПИСЬ ОПУБЛИКОВАНА\\n\\nID записи: " + VKJson.getString(posted, "post_id");
            }

            return "Ответ VK получен.\n\n" + limit(json, 4500);

        } catch (Exception e) {
            return "Не удалось разобрать ответ VK: " + e.toString() +
                "\n\nИсходный ответ:\n" + limit(json, 2500);
        }
    }

    private static String news(Object value) {
        Hashtable response = VKJson.asObject(value);
        Vector items = VKJson.getArray(response, "items");
        StringBuffer out = new StringBuffer();
        out.append("НОВОСТИ VK\n");
        out.append("Записей: ").append(items.size()).append("\n\n");

        for (int i = 0; i < items.size(); i++) {
            Hashtable post = VKJson.asObject(items.elementAt(i));
            String text = VKJson.getString(post, "text");
            String from = VKJson.getString(post, "from_id");
            String date = VKJson.getString(post, "date");

            out.append("────────────\n");
            if (from.length() > 0) out.append("Автор ID: ").append(from).append("\n");
            if (date.length() > 0) out.append("Дата: ").append(date).append("\n");
            if (text.length() == 0) text = "[запись без текста]";
            out.append(limit(text, 900)).append("\n");

            Vector attachments = VKJson.getArray(post, "attachments");
            if (attachments.size() > 0) {
                out.append("Вложения: ").append(attachments.size()).append("\n");
            }
            Vector copies = VKJson.getArray(post, "copy_history");
            if (copies.size() > 0) {
                Hashtable copy = VKJson.asObject(copies.elementAt(0));
                String copyText = VKJson.getString(copy, "text");
                if (copyText.length() > 0) {
                    out.append("Репост: ").append(limit(copyText, 400)).append("\n");
                }
            }
            out.append("\n");
        }

        if (items.size() == 0) out.append("Лента пуста или недоступна.");
        return out.toString();
    }

    private static String conversations(Object value) {
        Hashtable response = VKJson.asObject(value);
        Vector items = VKJson.getArray(response, "items");
        StringBuffer out = new StringBuffer();
        out.append("СООБЩЕНИЯ VK\n");
        out.append("Диалогов: ").append(items.size()).append("\n\n");

        for (int i = 0; i < items.size(); i++) {
            Hashtable item = VKJson.asObject(items.elementAt(i));
            Hashtable message = VKJson.getObject(item, "last_message");
            Hashtable peer = VKJson.getObject(item, "conversation");
            peer = VKJson.getObject(peer, "peer");
            String peerId = VKJson.getString(peer, "id");
            String from = VKJson.getString(message, "from_id");
            String text = VKJson.getString(message, "text");
            String date = VKJson.getString(message, "date");

            out.append("────────────\n");
            out.append("Собеседник ID: ").append(peerId).append("\n");
            if (from.length() > 0) out.append("Отправитель ID: ").append(from).append("\n");
            if (date.length() > 0) out.append("Дата: ").append(date).append("\n");
            out.append(text.length() == 0 ? "[вложение или пустое сообщение]" :
                limit(text, 700));
            out.append("\n\n");
        }

        if (items.size() == 0) out.append("Диалогов нет или доступ запрещён.");
        return out.toString();
    }

    private static String history(Object value) {
        Hashtable response = VKJson.asObject(value);
        Vector items = VKJson.getArray(response, "items");
        StringBuffer out = new StringBuffer();
        out.append("ИСТОРИЯ ДИАЛОГА\n");
        out.append("Сообщений: ").append(items.size()).append("\n\n");
        for (int i = 0; i < items.size(); i++) {
            Hashtable message = VKJson.asObject(items.elementAt(i));
            String from = VKJson.getString(message, "from_id");
            String text = VKJson.getString(message, "text");
            String date = VKJson.getString(message, "date");
            out.append("────────────\n");
            out.append("От: ").append(from).append("\n");
            if (date.length() > 0) out.append("Дата: ").append(date).append("\n");
            out.append(text.length() == 0 ? "[вложение или пустое сообщение]" : limit(text, 650));
            Vector attachments = VKJson.getArray(message, "attachments");
            if (attachments.size() > 0) {
                out.append("\nВложения: ");
                for (int j = 0; j < attachments.size(); j++) {
                    Hashtable attachment = VKJson.asObject(attachments.elementAt(j));
                    String type = VKJson.getString(attachment, "type");
                    if (j > 0) out.append(", ");
                    out.append(type.length() == 0 ? "файл" : type);
                }
            }
            out.append("\n\n");
        }
        if (items.size() == 0) out.append("История пуста или недоступна.");
        return out.toString();
    }
    private static String friends(Object value) {
        Hashtable response = VKJson.asObject(value);
        Vector items = VKJson.getArray(response, "items");
        StringBuffer out = new StringBuffer();
        out.append("ДРУЗЬЯ VK\n");
        out.append("Всего: ").append(items.size()).append("\n\n");

        for (int i = 0; i < items.size(); i++) {
            Object entry = items.elementAt(i);
            if (entry instanceof Hashtable) {
                Hashtable user = (Hashtable) entry;
                out.append(i + 1).append(". ");
                out.append(VKJson.getString(user, "first_name")).append(" ");
                out.append(VKJson.getString(user, "last_name"));
                out.append("\nID: ").append(VKJson.getString(user, "id")).append("\n");
                String city = VKJson.getString(
                    VKJson.getObject(user, "city"), "title");
                if (city.length() > 0) out.append("Город: ").append(city).append("\n");
            } else {
                out.append(i + 1).append(". ID: ").append(String.valueOf(entry)).append("\n");
            }
        }

        if (items.size() == 0) out.append("Список друзей пуст.");
        return out.toString();
    }

    private static String profile(Object value) {
        Vector users = VKJson.asArray(value);
        if (users.size() == 0) return "ПРОФИЛЬ\n\nПользователь не найден.";

        Hashtable user = VKJson.asObject(users.elementAt(0));
        StringBuffer out = new StringBuffer();
        out.append("МОЙ ПРОФИЛЬ VK\n\n");
        out.append(VKJson.getString(user, "first_name")).append(" ");
        out.append(VKJson.getString(user, "last_name")).append("\n");
        out.append("ID: ").append(VKJson.getString(user, "id")).append("\n");

        String city = VKJson.getString(VKJson.getObject(user, "city"), "title");
        if (city.length() > 0) out.append("Город: ").append(city).append("\n");

        String status = VKJson.getString(user, "status");
        if (status.length() > 0) out.append("\nСтатус: ").append(status).append("\n");

        String birthday = VKJson.getString(user, "bdate");
        if (birthday.length() > 0) out.append("День рождения: ").append(birthday).append("\n");

        String online = VKJson.getString(user, "online");
        if ("1".equals(online)) out.append("Статус: онлайн\n");
        else if ("0".equals(online)) out.append("Статус: не в сети\n");

        String photo = VKJson.getString(user, "photo_100");
        if (photo.length() > 0) out.append("\nАватар: доступен (photo_100)\n");

        return out.toString();
    }

    private static String groups(Object value) {
        Hashtable response = VKJson.asObject(value);
        Vector items = VKJson.getArray(response, "items");
        StringBuffer out = new StringBuffer();
        out.append("СООБЩЕСТВА VK\\n");
        out.append("Найдено: ").append(items.size()).append("\\n\\n");
        for (int i = 0; i < items.size(); i++) {
            Hashtable group = VKJson.asObject(items.elementAt(i));
            Hashtable nested = VKJson.getObject(group, "group");
            if (nested.size() > 0) group = nested;
            String name = VKJson.getString(group, "name");
            String id = VKJson.getString(group, "id");
            if (name.length() == 0) name = "Сообщество";
            out.append("────────────\\n");
            out.append(name).append("\\n");
            if (id.length() > 0) out.append("ID: ").append(id).append("\\n");
            String members = VKJson.getString(group, "members_count");
            if (members.length() > 0) out.append("Участников: ").append(members).append("\\n");
            String activity = VKJson.getString(group, "activity");
            if (activity.length() > 0) out.append(limit(activity, 160)).append("\\n");
            String description = VKJson.getString(group, "description");
            if (description.length() > 0) out.append(limit(description, 240)).append("\\n");
            out.append("\\n");
        }
        if (items.size() == 0) out.append("Список пуст или VK не предоставил доступ.");
        return out.toString();
    }

    private static String notifications(Object value) {
        Hashtable response = VKJson.asObject(value);
        Vector items = VKJson.getArray(response, "items");
        StringBuffer out = new StringBuffer();
        out.append("УВЕДОМЛЕНИЯ VK\\n");
        out.append("Событий: ").append(items.size()).append("\\n\\n");
        for (int i = 0; i < items.size(); i++) {
            Hashtable item = VKJson.asObject(items.elementAt(i));
            String type = VKJson.getString(item, "type");
            String date = VKJson.getString(item, "date");
            Hashtable feedback = VKJson.getObject(item, "feedback");
            Hashtable parent = VKJson.getObject(item, "parent");
            out.append("────────────\\n");
            if (type.length() > 0) out.append("Тип: ").append(type).append("\\n");
            if (date.length() > 0) out.append("Дата: ").append(date).append("\\n");
            String text = VKJson.getString(feedback, "text");
            if (text.length() == 0) text = VKJson.getString(parent, "text");
            if (text.length() > 0) out.append(limit(text, 500)).append("\\n");
            out.append("\\n");
        }
        if (items.size() == 0) out.append("Новых уведомлений нет или доступ к ним не выдан.");
        return out.toString();
    }

    private static String wall(Object value) {
        Hashtable response = VKJson.asObject(value);
        Vector items = VKJson.getArray(response, "items");
        StringBuffer out = new StringBuffer();
        out.append("СТЕНА VK\\n");
        out.append("Записей: ").append(items.size()).append("\\n\\n");
        for (int i = 0; i < items.size(); i++) {
            Hashtable post = VKJson.asObject(items.elementAt(i));
            out.append("────────────\\n");
            String date = VKJson.getString(post, "date");
            String text = VKJson.getString(post, "text");
            if (date.length() > 0) out.append("Дата: ").append(date).append("\\n");
            out.append(text.length() == 0 ? "[запись без текста]" : limit(text, 850)).append("\\n");
            Hashtable likes = VKJson.getObject(post, "likes");
            String count = VKJson.getString(likes, "count");
            if (count.length() > 0) out.append("Нравится: ").append(count).append("\\n");
            Hashtable comments = VKJson.getObject(post, "comments");
            count = VKJson.getString(comments, "count");
            if (count.length() > 0) out.append("Комментарии: ").append(count).append("\\n");
            out.append("\\n");
        }
        if (items.size() == 0) out.append("На стене пока нет записей или доступ закрыт.");
        return out.toString();
    }

    private static String photos(Object value) {
        Hashtable response = VKJson.asObject(value);
        Vector items = VKJson.getArray(response, "items");
        StringBuffer out = new StringBuffer();
        out.append("ФОТОГРАФИИ VK\n");
        out.append("Фотографий: ").append(items.size()).append("\n\n");

        for (int i = 0; i < items.size(); i++) {
            Hashtable photo = VKJson.asObject(items.elementAt(i));
            out.append("Фото ").append(i + 1).append("\n");
            out.append("ID: ").append(VKJson.getString(photo, "id")).append("\n");
            String text = VKJson.getString(photo, "text");
            if (text.length() > 0) out.append(limit(text, 250)).append("\n");
            Hashtable likes = VKJson.getObject(photo, "likes");
            String count = VKJson.getString(likes, "count");
            if (count.length() > 0) out.append("Нравится: ").append(count).append("\n");
            out.append("\n");
        }

        if (items.size() == 0) out.append("Фотографий нет или доступ запрещён.");
        out.append("\nПримечание: просмотр самих изображений добавим отдельным модулем.");
        return out.toString();
    }

    private static String limit(String value, int max) {
        if (value == null) return "";
        if (value.length() <= max) return value;
        return value.substring(0, max) + "...";
    }
}
