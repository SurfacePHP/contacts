# surfacephp/contacts

Phone contact picker and system contact editor. pick returns name and phone or null on cancellation. add returns true on handoff only. No bulk contact permission required.

Android 13+ · MIT. Install from a private Composer repository and rebuild the app.
Each call returns a `Surface\NativeRequest`; handle errors and cancellation.

```php
use Surface\Contacts\Contacts;
```

- `Contacts::pick()`
- `Contacts::add(string $name, string $phone, string $email = '', bool $waitForResult = false)`

Pass `waitForResult: true` to wait for the editor to return. `saved` means
the editor returned `RESULT_OK`. `unconfirmed` covers cancellation and
editors that do not report saves. Neither result requires reading the address book.
