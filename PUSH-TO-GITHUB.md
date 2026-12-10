# Загрузить на GitHub без git на телефоне

`git` и `gh` на устройстве нет, поэтому через браузер. Два пути — второй быстрее.

---

## Путь А: веб-интерфейс (5 минут, ничего ставить не надо)

1. Открой github.com/new
   - **Repository name:** `ezswing`
   - **Public** (для бесплатных Actions это обязательно)
   - **Add a README file** — НЕ ставь галочку, у нас свой README
   - **Create repository**

2. На странице пустого репо нажми **uploading an existing file**
   (или `Add file → Upload files`).

3. Перетащи **содержимое** папки `ezswing`, не саму папку:
   ```
   .github/
   .gitignore
   README.md
   build.gradle
   gradle.properties
   settings.gradle
   gradle/
   src/
   ```
   ⚠️ `.github` и `.gitignore` начинаются с точки — в файловом менеджере Android
   они могут быть скрыты. Включай показ скрытых файлов (в большинстве
   файловых менеджеров — три точки в углу → «Показывать скрытые»).

   Если браузер упрямится и не даёт залить папку `.github` — забей,
   Actions можно создать позже: `Add file → Create new file`, имя
   `.github/workflows/build.yml`, вставь содержимое файла.

4. Внизу **Commit changes**.

5. Вкладка **Actions** → workflow `build` → **Run workflow** → **Run workflow**.
   Через 2–4 минуты (первый прогон тянет Gradle и loom-кэш) внутри прогона
   появится блок **Artifacts** → `ezswing-jar`. Скачивается как zip,
   внутри `ezswing-1.0.0.jar`.

6. Кидаешь jar в `.minecraft/mods`, ставишь Fabric Loader 0.16+ и Fabric API — всё.

---

## Путь Б: приложение GitHub (быстрее, но нужен аккаунт в приложении)

1. Поставь **GitHub** из Play Store, залогинься.
2. `+` → **New repository** → имя `ezswing`, Public, без README.
3. В репо `+` (или «Add file») → **Upload files** → выбираешь папку `ezswing` целиком.
   Приложение умеет заливать папки, в отличие от мобильного браузера.
4. Дальше как в пути А, шаги 5–6.

---

## Если хочешь нормальный git-workflow с телефона

Не нужно для одного мода, но если планируешь ещё проекты:

- **Termux** (F-Droid, не Play-версия — она устаревшая):
  ```bash
  pkg install git gh
  gh auth login
  gh repo create ezswing --public --source=. --push
  ```
- или **MGit**, **GitJournal**, **Working Copy** (iOS) — гуи-клиенты.

---

## Проверка, что Actions не сломается

Три вещи, которые чаще всего роняют сборку Fabric-мода в CI:

| симптом в логе | причина | фикс |
|---|---|---|
| `Could not find fabric-loom` | версия loom в `gradle.properties` не существует | сверить на fabricmc.net/develop |
| `Incompatible Minecraft version` | `fabric_version` не для 1.21.11 | взять строку из fabricmc.net/develop |
| `Unsupported class file major version` | JDK не 21 | в workflow уже стоит 21, не менять |

Всё остальное — компиляция миксина. Если маппинги разъехались, в логе будет
`@Inject could not find method updateSwimming` — тогда `gradle genSources`
и подставить актуальное имя.
