# 🌌 VoidMarket v1.1.0

A premium, high-performance dynamic black market plugin for Minecraft servers. **VoidMarket** brings a living economy to your world with fluctuating prices, visual trend analysis, and immersive NPC merchants.

---

## ✨ Features

*   📈 **Dynamic Economy Engine**: Prices fluctuate based on a Brownian Motion algorithm with configurable volatility.
*   📊 **Visual Trend Graphs**: Real-time sparkline graphs (e.g., `  ▂ ▃ ▄ ▅ ▆ ▇ █`) displayed directly in item tooltips.
*   👤 **The Void Merchant**: Spawn physical NPC merchants in your world without needing extra dependencies like Citizens.
*   🎭 **Sleek Premium GUI**: A modern Purple/Black frame design with rich text (MiniMessage) and audio feedback.
*   💳 **Vault Integration**: Fully compatible with all major economy plugins.
*   🔌 **PlaceholderAPI Support**: Display current market prices on scoreboards, TAB, or holograms.
*   🛡️ **Security Hardened**: Built-in protection against drag-dupes and transaction race conditions.

---

## 🛠️ Commands & Permissions

| Command | Description | Permission |
|:---|:---|:---|
| `/voidmarket` | Open the market menu | `voidmarket.use` |
| `/vm spawnnpc` | Spawn a merchant at your location | `voidmarket.admin` |
| `/vm removenpcs` | Remove all Void Merchants | `voidmarket.admin` |
| `/vm update` | Force an immediate price shift | `voidmarket.admin` |
| `/vm reload` | Reload configuration and data | `voidmarket.admin` |

---

## 🔗 Placeholders

Use these with **PlaceholderAPI** to show market data anywhere:

*   `%voidmarket_price_<material>%`: Current market price (e.g., `542.50`)
*   `%voidmarket_trend_<material>%`: Visual trend icon (▲, ▼, or ■)
*   `%voidmarket_change_<material>%`: Price difference since last update (e.g., `+12.40`)

---

## ⚙️ Configuration

Items are defined in `config.yml` with precision controls:

```yaml
items:
  DIAMOND:
    base-price: 500.0   # Starting price
    min-price: 200.0    # Price floor
    max-price: 1000.0   # Price ceiling
    volatility: 0.1     # 10% max swing per update
```

---

## 🚀 Installation

1.  Drop `voidmarket-1.1.0.jar` into your `plugins/` folder.
2.  Ensure **Vault** is installed on your server.
3.  (Optional) Install **PlaceholderAPI** for HUD integration.
4.  Restart your server and start trading!

---

## 📄 License & Security
VoidMarket is security-hardened. For detailed audit findings and technical patch info, see [SECURITY.md](./SECURITY.md).
