# Bukkit Events & Integration

[← Back to README](../../README.md)

The plugin provides custom events in the `io.github.mcoriax.mcidentity.bukkit.event` package. All events extend `MCIdentityEvent` and support Folia's asynchronous context. The event system works across all supported platforms — **SpigotMC**, **PaperMC**, and **Folia**.

## Custom Bukkit Events

<details>
<summary><code>MCIdentityEvent</code></summary>

- **Description**: The abstract base class for every MCIdentity event.
- **Support**: Automatically handles asynchronous state based on `Bukkit.isPrimaryThread()`.

```java
public abstract class MCIdentityEvent extends Event {
    protected MCIdentityEvent() {
        super(!Bukkit.isPrimaryThread());
    }
}
```
</details>

<details>
<summary><code>MCIdentityStatAddEvent</code></summary>

- **Description**: Fired before a player spends stat points with `/identity stats add`. Nothing has changed yet when it fires. A stat written through `MCIdentityProvider` does not fire it.
- **Data**: `Player`, `UUID playerUuid`, `String statKey`, `int amount`.
- **Cancellable**: Yes. Cancelling keeps the stat and the points.

```java
public class MCIdentityStatAddEvent extends MCIdentityEvent implements Cancellable {
    public Player getPlayer();
    public UUID getPlayerUuid();
    public String getStatKey();
    public int getAmount();
}
```
</details>

<details>
<summary><code>MCIdentityKeyWearEvent</code> and <code>MCIdentityKeyUnwearEvent</code></summary>

- **Description**: Fired after a player put an identity key on, or after it came off by command or death.
- **Data**: `Player`, `UUID keyUuid`, and for unwear `KeyCause cause`.
- **Cancellable**: No.
</details>

<details>
<summary><code>MCIdentityDodgeEvent</code></summary>

- **Description**: Fired when the agility stat of a player is about to cancel a hit.
- **Data**: `Player`, `Entity damager`.
- **Cancellable**: Yes. Cancelling lets the hit land.

```java
public class MCIdentityDodgeEvent extends MCIdentityEvent implements Cancellable {
    public Player getPlayer();
    public Entity getDamager();
}
```
</details>
