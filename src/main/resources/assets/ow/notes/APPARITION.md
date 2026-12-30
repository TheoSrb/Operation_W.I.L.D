# Faire apparaître une note

Ajouter une ligne `Apparition :` dans l'en-tête du fichier français (`fr/`), puis relancer le jeu.
Chaque ligne est un endroit possible. Plusieurs lignes = plusieurs endroits.
Sans aucune ligne, la note n'apparaît jamais toute seule.

```
Titre : Ma note
Auteur : Mara
Apparition : biome=desert chance=3

Le texte.
```

## Les mots

| Mot | Effet | Exemple |
|---|---|---|
| `biome=` | un ou plusieurs biomes, ou un tag avec `#` | `biome=oil_abyss,desert` `biome=#is_ocean` |
| `structure=` | dans l'emprise d'une structure (une note par structure), pas forcément à l'intérieur d'un bâtiment | `structure=scarlet_lab,shipwreck` |
| `lieu=` | `surface`, `sol`, `grotte`, `fond` (fond de l'eau), `fosse` (tranchées des abysses), `mur_de_glace` (sous l'iceberg mère) | `lieu=grotte` |
| `chance=` | pourcentage de chunks (ou de structures) | `chance=3` |
| `hauteur=` | entre deux hauteurs | `hauteur=-160..-100` `hauteur=..0` |
| `sur=` | bloc sous la note | `sur=moss_block` |
| `près=` | bloc à moins de 6 blocs, pour viser une feature | `près=abyssal_kelp` |
| `écart=` | distance entre deux copies, 50 au minimum | `écart=200` |
| `position=` | un point précis (le bloc dessous doit être plein) | `position=120,-30,455` |

Sans `lieu=`, la note va en surface, ou au sol dans une structure.
Sans `chance=`, c'est 5 % des chunks, ou toutes les structures.

## En jeu

Les notes apparaissent seulement dans les zones jamais explorées.

- `/ownote` : nombre de copies placées et erreurs dans les règles
- `/ownote lights_out` : la copie la plus proche
