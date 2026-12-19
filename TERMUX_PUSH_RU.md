# VANTA → GitHub из Termux: фикс одной командой

Ваша ошибка из лога Actions была одна-единственная:
`Plugin with id 'net.minecraftforge' not found` (build.gradle, строка 5).
В ForgeGradle 2.3 правильный id плагина — **`net.minecraftforge.gradle.forge`**,
а перед `build` обязателен шаг **`setupDecompWorkspace`** (скачивает и декомпилирует MC 1.12.2).
Сборку локально в Termux делать **не надо** — это делает GitHub Actions на Java 8.

## Что исправлено в этом ZIP (vanta-fix.zip)
- `build.gradle` — правильный id плагина `net.minecraftforge.gradle.forge`; `build` сам зависит от `setupDecompWorkspace`; репозиторий Forge добавлен (`maven.minecraftforge.net` + legacy).
- `.github/workflows/build.yml` — добавлен шаг `setupDecompWorkspace`, wrapper генерируется в Actions (`gradle wrapper`), таймаут 45 мин.
- `GameEvents.java` — исправлен скриншот под 1.12.2 (`saveScreenshot(dir, null, w, h, Framebuffer)`); убрано `Keyboard.next()` внутри `KeyInputEvent` (ломал ввод, Forge уже сделал poll).
- `TERMUX_PUSH_RU.sh` + этот файл — одноразовый помощник пуша.

## Как запустить (Termux, 3 команды)
1. Скачайте **`vanta-fix.zip`** в Download (файл из этого проекта → он попадёт в `/storage/emulated/0/Download/`).
   Плюс рядом должен лежать **`TERMUX_PUSH_RU.sh`** — если его нет, скачайте и его туда же.

   Если `TERMUX_PUSH_RU.sh` скачан в Download, перенесите его в домашнюю папку одной командой:
   ```bash
   cp /storage/emulated/0/Download/TERMUX_PUSH_RU.sh $HOME/vanta-fix.sh
   ```

2. Запустите:
   ```bash
   bash $HOME/vanta-fix.sh
   ```
   Скрипт сам: найдёт ZIP в Download → распакет его → склонирует/откроет ваш репозиторий `~/vanta-import/vanta` → скопирует файлы → `git add/commit/push`.

3. Следите за сборкой:
   ```bash
   gh run list --repo a67170960-beep/vanta --limit 5
   gh run watch --repo a67170960-beep/vanta
   ```
   Зелёная сборка → скачайте JAR в Download одной командой:
   ```bash
   gh run download --repo a67170960-beep/vanta -n vanta-mod -D /storage/emulated/0/Download/vanta-jar
   ```
   Дальше JAR кладётся в `mods/` профиля Pojav 1.12.2 Forge (см. `POJAV_GUIDE_RU.md`).

## Частые ошибки именно у вас (и как чинить)
- **`Plugin with id 'net.minecraftforge' not found`** — уже исправлено (см. выше). Если увидите снова — значит, на GitHub легла старая версия build.gradle: перепушьте этот ZIP ещё раз.
- **`fatal: unable to access ... Could not resolve host`** — нет интернета/Wi-Fi у Termux, повторите push.
- **`gh: command not found`** — поставьте: `pkg install gh` (или качайте JAR просто с вкладки Actions в браузере).
- **Пуш отклонён (permission / 403)** — в Termux нужен `gh auth login` (выбор HTTPS → Login with a web browser) перед первым push; скрипт это не делает за вас.
- **Actions долго висит на setupDecompWorkspace** — это нормально (5–15 мин), он качает MC 1.12.2 и декомпилирует. Не отменяйте раньше 20 минут.
