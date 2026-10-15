Récupération des fichiers .env

```bash
set -a && source config.env && set +a
```

Lancement spring et mongodb

```bash
sudo systemctl start mongod
mvn spring-boot:run
```
