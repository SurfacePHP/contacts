<p align="center">
  <a href="https://github.com/SurfacePHP/surface"><img src="docs/banner.svg" alt="SurfacePHP Contacts" width="100%"></a>
</p>

<p align="center"><strong>Let the user choose a phone number or create a contact without reading their address book.</strong></p>

<p align="center">
  <a href="https://packagist.org/packages/surfacephp/contacts"><img alt="Packagist downloads" src="https://img.shields.io/packagist/dt/surfacephp/contacts?style=flat-square&amp;logo=packagist"></a>
</p>

<p align="center">
  <a href="#installation">Installation</a> ·
  <a href="#usage">Usage</a> ·
  <a href="src/Contacts.php">PHP API</a> ·
  <a href="https://github.com/SurfacePHP/surface/blob/main/docs/plugins.md">Plugin guide</a> ·
  <a href="LICENSE">MIT</a> ·
  <a href="#sponsors">Sponsors</a>
</p>

## Installation

```sh
composer require surfacephp/contacts
```

Rebuild your Android app (API 33+).

The iOS development backend presents the system phone-number picker or
new-contact editor. Set `SURFACE_APPLE_NSContactsUsageDescription` for your app.

## Usage

Open the system contact editor with a name and number filled in:

```php
use Surface\Contacts\Contacts;

$editor = Contacts::add('Alex Chen', '+12025550142', waitForResult: true);
```

<details>
<summary>API notes and limitations</summary>

Phone contact picker and system contact editor. pick returns name and phone or null on cancellation. add returns true on handoff only. No bulk contact permission required.

- `Contacts::pick()`
- `Contacts::add(string $name, string $phone, string $email = '', bool $waitForResult = false)`

Pass `waitForResult: true` to wait for the editor to return. `saved` means
the editor returned `RESULT_OK`. `unconfirmed` covers cancellation and
editors that do not report saves. Neither result requires reading the address book.

</details>

## Sponsors

**Fully funded by [Layeron](https://layeron.dev).** · [Open Collective](https://opencollective.com/surfacephp) · [Become a sponsor](https://github.com/SurfacePHP/surface#sponsors)


## Desktop support

Linux, Windows and macOS: pick reads the first phone number from a user-selected UTF-8 vCard (1 MiB maximum). add opens a temporary vCard in the default handler. Saving is unconfirmed. Requires Zenity on Linux. Temporary exports may remain after early app exit.
