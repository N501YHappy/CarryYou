<div align="center">

<p>
  <img src="Preview/CarryYouIcon.png" width="180" alt="CarryYou Icon" />
</p>

</div>

<h1 align="center">CarryYou</h1>

<div align="center">

<h3>把玩家抱起来的 Minecraft 插件喵，不止玩家喵</h3>

<p>
  <a href="https://github.com/N501YHappy/CarryYou/releases/latest">
    <img alt="Latest release" src="https://img.shields.io/badge/%E6%9C%80%E6%96%B0%E7%89%88%E6%9C%AC-3.0-0aa344?logo=gradle" />
  </a>
  <a href="https://github.com/N501YHappy/CarryYou">
    <img alt="GitHub Repository" src="https://img.shields.io/badge/%E6%BA%90%E4%BB%A3%E7%A0%81-GitHub-00aeec?logo=github" />
  </a>
  <a href="https://carryyou.n501yhappy.top">
    <img alt="Documentation" src="https://img.shields.io/badge/%E6%8F%92%E4%BB%B6%E6%96%87%E6%A1%A3-VitePress-fb8899?logo=readthedocs" />
  </a>
  <a href="https://bstats.org/plugin/bukkit/CarryYou/29710">
    <img alt="bStats" src="https://img.shields.io/badge/bStats-Statistics-eacd76?logo=google-analytics" />
  </a>
</p>

<p>
  <img alt="Minecraft Version" src="https://img.shields.io/badge/%E6%B8%B8%E6%88%8F%E7%89%88%E6%9C%AC-1.17.1%2B-4E6B33?logo=luanti" />
  <a href="https://papermc.io/software/folia/">
    <img alt="Folia" src="https://img.shields.io/badge/Folia-%E6%94%AF%E6%8C%81-EEEEEE?logo=thymeleaf" />
  </a>
  <img alt="License" src="https://img.shields.io/badge/License-GPL--2.0-blue" />
</p>

</div>

---
## 项目简介 / About

CarryYou 是一个可以玩家**抱起来并携带**其他实体（包括 TNT 或者苦力怕什么的，只是不知道有什么用）的 Minecraft 插件。服务器管理员可以自由配置哪些世界、哪些生物禁止被抓举，普通玩家也能通过权限控制是否可以抓取他人或是否允许被抓取。

---

> [!TIP]
> 提前说一下，默认是 **潜行 + 右键**触发，**潜行 + 右键**就可以了，因为 ...


## 快速体验 / Getting Started

### 下载插件

在[Release里面](https://github.com/N501YHappy/CarryYou/releases/latest)或[直达小链接](https://pluginversion.n501yhappy.top/carryyou/download)下载 `CarryYou.jar`。

### 本地构建

1. 克隆仓库：
   ```bash
   git clone https://github.com/N501YHappy/CarryYou.git
   cd CarryYou
   ```
2. 使用 JDK 21 构建：
   ```bash
   ./gradlew build
   ```
3. 将生成的 `CarryYou.jar` 放入服务端的 `plugins/` 目录后启动或重启服务器。
4. 修改配置后可使用 `/cy reload` 重新加载。

---

## 使用方法 / Usage

### 抓取实体

1. **潜行**（按住 Shift 键）。
2. **右键**目标实体（默认触发方式；可在配置中改为 Shift + F）。
3. 成功抓取后，实体会坐在你头上。

> [!NOTE]
> 两次抓取之间需要等待冷却（可在配置中设置），管理员不受限制。

### 放下实体

1. **轻拿轻放**：潜行状态下再次按下触发键。
2. **大力飞天**：左键 / 右键甩出。

### 挣脱

被抓取时快速连点左键，达到所需 CPS 即可挣脱；有虚弱 Buff 时无法挣脱。

### 预览图

<div align="center">

![cxk](https://gh-proxy.org/https://github.com/N501YHappy/CarryYou/blob/main/Preview/img.png)
![nya](https://gh-proxy.org/https://github.com/N501YHappy/CarryYou/blob/main/Preview/img2.png)

</div>

---

## 配置说明 / Configuration

配置文件位于 `plugins/CarryYou/config.yml`，主要选项如下：

| 配置项 | 说明 | 默认值 |
| :--- | :--- | :--- |
| `check_update` | 启动时是否检查更新 | `true` |
| `prefix` | 插件消息前缀 | `&7[&aCarry&bYou&7]` |
| `locales` | 内置语言（`zh_cn` 或 `en_us`） | `zh_cn` |
| `needed_cps` | 挣脱所需的每秒点击次数 | `6.0` |
| `cooldown` | 抱起冷却时间（毫秒），管理员不受限制 | `1000` |
| `deny_worlds` | 禁止抓举的世界列表 | `world_the_end` |
| `deny_entities` | 禁止抓举的实体列表 | `ender_dragon` |
| `trigger.shift_f` | `true` 为 Shift + F，`false` 为 Shift + 右键 | `false` |
| `fun.with_chicken` | 抱起鸡时给予缓降效果 | `true` |
| `fun.with_creeper` | 抱起苦力怕时不会爆炸 | `true` |
| `throw_power.attack` | 左键 / 攻击丢出的力度 | `0.9` |
| `throw_power.interact` | 右键丢出的力度 | `0.4` |

**进度条设置（`progress_bar`）**

| 配置项 | 说明 |
| :--- | :--- |
| `length` | 进度条长度（字符数） |
| `left` / `right` | 进度条左右符号 |
| `empty` / `filled` | 未完成 / 已完成部分符号 |

详细说明请查看[在线文档](https://carryyou.n501yhappy.top/)。

---

## 命令与权限 / Commands & Permissions

### 命令

| 命令 | 说明 | 权限 |
| :--- | :--- | :--- |
| `/carryyou`（别名 `/cy`） | 切换自己是否允许被抱起 | `carryyou.can_toggle` |
| `/cy on` | 允许自己被抱起 | `carryyou.can_toggle` |
| `/cy off` | 禁止自己被抱起 | `carryyou.can_toggle` |
| `/cy reload` | 重新加载插件配置 | `carryyou.reload` |

### 权限节点

| 权限 | 说明 | 默认值 |
| :--- | :--- | :--- |
| `carryyou.reload` | 允许重新加载插件配置 | `op` |
| `carryyou.uncarried` | 禁止被抓取（“抱不了！”） | `false` |
| `carryyou.unbreak` | 禁止挣脱（“跑不了！”） | `false` |
| `carryyou.can` | 允许抱起他人 | `true` |
| `carryyou.can_toggle` | 允许切换自己是否被抱起 | `true` |

---

## 平台兼容 / Compatibility

### 服务端

- 支持 **Bukkit / Spigot / Paper** 1.17.1 及以上版本。
- 原生支持 **Folia**。

### 支持一些东西

| 插件 | 说明 |
| :--- | :--- |
| WorldGuard | 领地内抓举保护 |
| Residence | 领地内抓举保护 |
| Dominion | 领地内抓举保护 |
| GSit | 坐下状态兼容 |

---

## 开发者 API / Developer API

- API 文档与接入方式见[文档页面](https://carryyou.n501yhappy.top/)。

---

## 问题反馈 / Bug Report

遇到 Bug 不要憋着不说！

1. 在 [GitHub Issues](https://github.com/N501YHappy/CarryYou/issues) 提交问题。
2. 或联系 QQ：3029340076。

> [!TIP]
> 汇报 Bug 时带上 **插件版本**、**服务端类型与版本**、**报错信息** 和 **复现步骤（如果你知道的花）**，否则我会算一卦：凶

如果插件无法在你的服务端上运行，作者的锅喵，告诉作者喵

---

## 贡献指南 / Contributing

### 如果你是开发者

fork 下来之后提交 PR 谢谢喵！

### 如果你想依赖这个插件

看看 [开发者文档](https://carryyou.n501yhappy.top/)。

### 如果你是用户

1. 遇到 Bug 不要憋着不说！
2. 有什么主意欢迎在 Issues 提出，或通过邮件 / QQ 联系。
3. 汇报 Bug 记得带上插件版本、服务端和报错信息。

> 我知道我插件写的很烂，但是如果有 Bug 记得告诉我 qwq

---

## 鸣谢 / Reference

- 感谢所有提交 Issue、PR 与反馈建议的好猫娘

---

<div align="center">

![bstats](https://bstats.org/signatures/bukkit/CarryYou.svg)

</div>

---

## 许可 / License

- CarryYou 使用 **GPL-2.0** 发布，请勿将源代码经修改后二次分发或用于商业用途。
- 详细条款见 [LICENSE](./LICENSE)。
