#!/data/data/com.termux/files/usr/bin/bash
# VANTA: push фиксированных файлов в GitHub из одного ZIP в Download.
# Запуск одной командой (см. TERMUX_PUSH_RU.md). Файл НЕ собирает мод локально в Termux —
# сборка идёт в GitHub Actions (Java 8 + Gradle 4.10.3 там уже настроены).

set -e

REPO_DIR="$HOME/vanta-import/vanta"
ZIP_PATH="/storage/emulated/0/Download/vanta-fix.zip"
TMP="/tmp/vanta-fix-$$"

echo "=== VANTA Termux push helper ==="
echo "Repo dir : $REPO_DIR"
echo "ZIP      : $ZIP_PATH"

if [ ! -f "$ZIP_PATH" ]; then
  echo "НЕ НАШЁЛ $ZIP_PATH"
  echo "Скачайте vanta-fix.zip в Download (карточка загрузки выше), затем запустите скрипт снова:"
  echo "  bash \$HOME/vanta-fix.sh"
  exit 1
fi

if ! command -v unzip >/dev/null 2>&1; then
  echo "Ставлю unzip..."
  pkg install -y unzip
fi
if ! command -v git >/dev/null 2>&1; then
  pkg install -y git
fi

mkdir -p "$TMP"
unzip -o "$ZIP_PATH" -d "$TMP" >/dev/null

if [ ! -d "$REPO_DIR/.git" ]; then
  echo "Клонирую репозиторий..."
  mkdir -p "$(dirname "$REPO_DIR")"
  git clone https://github.com/a67170960-beep/vanta.git "$REPO_DIR"
fi

cd "$REPO_DIR"
echo "Обновляю файлы из ZIP (корень ZIP = корень репозитория)..."
# Копируем всё содержимое ZIP в корень репозитория (включая скрытый .github)
cp -a "$TMP/." ./

echo "=== git status ==="
git status --short

git add -A
if git diff --cached --quiet; then
  echo "Изменений нет — пушить нечего. Возможно, ZIP уже применён."
  exit 0
fi

echo "Коммичу..."
git commit -m "fix: forge plugin id, setupDecompWorkspace step, screenshot/keys APIs (Termux push)"

echo "Пушу в main..."
git push origin main

echo ""
echo "ГОТОВО. Теперь сборка:"
echo "  gh run list --repo a67170960-beep/vanta --limit 5"
echo "  gh run watch --repo a67170960-beep/vanta"
echo "После зелёной сборки JAR будет в артефакте vanta-mod на вкладке Actions."
echo "Команда скачать JAR прямо в Download:"
echo "  gh run download --repo a67170960-beep/vanta -n vanta-mod -D /storage/emulated/0/Download/vanta-jar"
