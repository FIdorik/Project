# Отправка проекта на GitHub из Git Bash

Изменения уже находятся в локальном репозитории `D:\Project\submission`.
Клонировать репозиторий повторно не нужно. Код ниже выполняет отправку
в https://github.com/FIdorik/Project, ветка main.

Сначала проверьте список файлов:

```bash
cd /d/Project/submission
git status
git remote -v
git branch --show-current
```

Должны быть origin с адресом `https://github.com/FIdorik/Project.git`
и ветка main. Если это так, выполните по порядку:

```bash
git add elevator-simulator .github/workflows/elevator.yml
git diff --cached --stat
git commit -m "Add JUnit tests, Docker setup and control work 3 report"
git pull --rebase origin main
git push -u origin main
```

`git add` включает исходники, тесты, Dockerfile, ТЗ, отчёт и инструкции.
Каталог target и результаты локальной компиляции исключены через .gitignore.
Журналы проверок из evidence включены намеренно: они подтверждают результаты.
Служебные журналы установки Docker и состояние компонентов Windows исключены.

Если `git pull --rebase` сообщает о конфликте, остановитесь и разрешите его
перед push. Не используйте `--force`. Если commit сообщает `nothing to commit`,
изменения уже закоммичены: проверьте `git log -1 --oneline` и продолжите с pull.

При первом push Git Credential Manager может открыть окно входа GitHub.
Войдите под аккаунтом с правом записи в FIdorik/Project. Пароль аккаунта
не вводится вместо токена в терминале; используйте предложенный вход в браузере.

После успешной отправки:

```bash
git status
git log -1 --oneline
```

Откройте вкладку Actions репозитория и workflow `Elevator tests and Docker`.
Новый push запускает проверку на Ubuntu. Дождитесь зелёного статуса.
Артефакт `elevator-check-results` содержит журналы проверок.

Эти команды подготовлены для самостоятельного выполнения. Автоматический
commit, push и публикация в рамках подготовки отчёта не выполняются.
