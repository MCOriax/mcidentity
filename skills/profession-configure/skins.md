# Skins

A skin is the texture of the head that stands for the profession in the menu of `/identity`. It does not change how the player looks in the world.

```yaml
system_code: tank
display_name: "Tank"

skins:
  - "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZTEzNWExMzUwMjc4MDNiZGMzMmUyNDFjZmNkOTNhZWJjNzNjZTBhZWViZjEzY2ZlODI2ZDk2NGY2ZTcyZTQ3In19fQ=="
  - "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYjE3OTJlYWQ4MzE0OWQ3MTI5YjBmNmFhZGQ4OWMxMmUwZTc3OWNmZmY0YWFiMTI2YTZhMzhiY2FjZDQ2YTljNiJ9fX0="
```

- The menu shows the first texture. MCIdentity keeps the others for other plugins, which read them with `provider.getProfession("tank").skins()`.
- Without `skins` the menu shows the head of the player who looks at it.
- A value is a Base64 texture. Keep it on one line, in quotes, exactly as it was copied.

## Where to Get a Texture

1. Find a head on a site such as minecraft-heads.com.
2. Copy the field that is called "Value". It is a long text that starts with `eyJ0ZXh0dXJlcyI6`.

A texture is the address of a picture on `textures.minecraft.net`. To make the value from such an address, put it into this text and encode the text with Base64:

```json
{"textures":{"SKIN":{"url":"http://textures.minecraft.net/texture/THE_ID_OF_THE_TEXTURE"}}}
```

On Linux: `printf '%s' '{"textures":...}' | base64 -w 0`
