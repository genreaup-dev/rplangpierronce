# RPLang — plugin de langues custom au chat (Paper)

Affiche les messages de chat dans une police de ton resource pack, par joueur,
avec sélection de langue (`/lang`) et gating par permission pour le RP.

## Compiler

Pré-requis : JDK (21 pour MC 1.20.5+/1.21, sinon 17) et Maven.

```
cd RPLang
mvn package
```

Le jar sort dans `target/RPLang-1.0.0.jar`. Tu le déposes dans `plugins/` du serveur.

## Avant de compiler, adapte à TA version

1. `pom.xml` : la version `paper-api` (ex: `1.20.1-R0.1-SNAPSHOT`) et `maven.compiler.release` (17 ou 21).
2. `plugin.yml` : la ligne `api-version`.

## Le binôme indispensable : le resource pack

Le plugin se contente de dire « affiche ce texte dans la police X ». Pour que X
existe côté client, il faut que le resource pack du serveur fournisse les providers
correspondants :

- config `font: "rpglang:elfique"` -> fichier `assets/rpglang/font/elfique.json`

Si le joueur n'a pas le pack, il voit du texte normal (pas de glyphes). Pense à
forcer/proposer le pack via `server.properties` (`resource-pack` + `require-resource-pack`).

## Permissions

- `rplang.speak.<langue>` : autorise à parler cette langue (ex: `rplang.speak.elfique`).
- `rplang.speak.*` : toutes.

À donner par race/grade via LuckPerms. Un joueur sans la permission ne peut pas
basculer dans la langue.

## Limites / à savoir

- Le renderer reconstruit le format `pseudo: message`. Si tu utilises déjà un plugin
  de chat (LuckPerms + chat plugin, etc.), il peut y avoir conflit de format : dans ce
  cas il vaut mieux intégrer l'appel `.font(...)` dans le format de ton plugin de chat
  plutôt que d'utiliser ce renderer.
- Tout le monde (avec le pack) voit les glyphes. Ça rend une langue étrangère illisible
  "à l'œil", ce qui suffit pour l'ambiance. Si tu veux que les non-locuteurs voient du
  charabia différent (et pas juste une autre police), c'est un cran au-dessus : on
  brouille le texte par viewer selon ses permissions. Dis-moi si tu veux cette version.
