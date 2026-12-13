package dev.surfacephp.plugins.contacts;

import android.app.Activity;
import dev.surfacephp.app.SurfacePlugin;
import java.util.function.Consumer;
import org.json.JSONException;
import org.json.JSONObject;
import android.content.Intent;
import android.provider.ContactsContract;
import android.provider.ContactsContract.CommonDataKinds.Phone;
import android.database.Cursor;
import android.content.ContentResolver;
import android.net.Uri;

public final class Contacts implements SurfacePlugin {
    private static void reply(Consumer<JSONObject> done, Object value, String error) {
        try {
            JSONObject response = new JSONObject().put("ok", error == null);
            if (error != null) response.put("error", error);
            else response.put("value", value == null ? JSONObject.NULL : value);
            done.accept(response);
        } catch (JSONException invalid) {
            throw new IllegalStateException(invalid);
        }
    }

    @Override
    public void call(Activity a, String op, JSONObject p, Consumer<JSONObject> done) {
        try {
            if ("pick".equals(op)) {
                if (pending != null) throw new IllegalStateException("Picker already open");
                a.startActivityForResult(new Intent(Intent.ACTION_PICK, Phone.CONTENT_URI), PICK);
                resolver = a.getContentResolver();
                pending = done;
            } else if ("add".equals(op)) {
                Intent intent = new Intent(Intent.ACTION_INSERT, ContactsContract.RawContacts.CONTENT_URI)
                    .putExtra(ContactsContract.Intents.Insert.NAME, p.getString("name"))
                    .putExtra(ContactsContract.Intents.Insert.PHONE, p.getString("phone"))
                    .putExtra(ContactsContract.Intents.Insert.EMAIL, p.optString("email"));
                if (p.optBoolean("waitForResult")) {
                    if (editor != null) throw new IllegalStateException("Contact editor already open");
                    intent.putExtra("finishActivityOnSaveCompleted", true);
                    a.startActivityForResult(intent, ADD);
                    editor = done;
                } else {
                    a.startActivity(intent);
                    reply(done, true, null);
                }
            } else throw new IllegalArgumentException("Unknown operation");
        } catch (Exception error) {
            reply(done, null, error.toString());
        }
    }
    private static final int PICK = 0x5c31;
    private static final int ADD = 0x5c34;
    private Consumer<JSONObject> editor;
    private ContentResolver resolver;
    private Consumer<JSONObject> pending;

    @Override
    public void onActivityResult(int code, int result, Intent data) {
        if (code == ADD && editor != null) {
            Consumer<JSONObject> callback = editor;
            editor = null;
            reply(callback, result == Activity.RESULT_OK ? "saved" : "unconfirmed", null);
            return;
        }
        if (code != PICK || pending == null) return;
        Consumer<JSONObject> done = pending;
        pending = null;
        if (result != Activity.RESULT_OK || data == null || data.getData() == null) {
            reply(done, null, null);
            return;
        }
        Uri uri = data.getData();
        if (!ContactsContract.AUTHORITY.equals(uri.getAuthority()) || !"content".equals(uri.getScheme())) {
            reply(done, null, "Invalid contact URI");
            return;
        }
        new Thread(() -> {
            try (Cursor c = resolver.query(uri, new String[]{Phone.DISPLAY_NAME, Phone.NUMBER}, null, null, null)) {
                if (c == null || !c.moveToFirst()) throw new IllegalStateException("Contact unavailable");
                reply(done, new JSONObject().put("name", c.getString(0)).put("phone", c.getString(1)), null);
            } catch (Exception e) {
                reply(done, null, e.toString());
            }
        }).start();
    }
}
