# Buckme Android 项目素材包

此素材包供代码生成 Agent 作为品牌、角色和 UI 视觉参考。

## 素材优先级

1. `brand/buckme_logo.png`：Buckme Logo 主参考，优先用于启动页、首页品牌区和应用图标设计。
2. `characters/mascot_five_stage_reference.webp`：用户最终确认的五阶段小人设计参考，是角色外观、线条、胡茬、伤疤、眼神和幽默气质的首要依据。
3. `ui_references/`：界面布局和组件风格参考。优先参考首页余额卡片、储蓄目标卡片、底部操作弹层、交易列表和紫色圆角组件。
4. `original_references/`：用户最初提供的原始截图，用于确认最初的业务布局与图形轮廓。

## 使用注意

- 不要把整张设计稿直接设为 App 背景；请将其拆解为独立界面和真实交互组件。
- 五阶段角色图目前是带底色、卡片和文字的参考拼图，不应直接作为首页小人图。请基于它重新绘制或裁切，输出五张独立、透明背景 PNG：`mascot_poor.png`、`mascot_struggling.png`、`mascot_neutral.png`、`mascot_near_goal.png`、`mascot_goal_reached.png`。
- 保持五张角色的轮廓、紫色背边、灰紫色面部、胡茬、额头疤痕和丑萌幽默风格一致。
- 穷困阶段保留流泪、黑眼圈、胡茬和苍蝇；最后阶段保留墨镜、金链、得意表情和金币/钞票/星光。不得使用香烟、雪茄、电子烟或烟雾道具，可用泡泡糖泡泡、牙签或金币替代。
- 去除角色卡片边框、百分比、中文标题及大块背景，只保留角色主体和少量有助表达状态的装饰元素；确保透明边缘干净。
- 用户已完成宣传视频。请在项目中查找用户实际视频文件；若尚未放入项目，预留 `app/src/main/res/raw/intro_video.mp4`，不要伪造或覆盖视频。

## 推荐 Android 资源位置

- `app/src/main/res/drawable-nodpi/buckme_logo.png`
- `app/src/main/res/drawable-nodpi/mascot_poor.png`
- `app/src/main/res/drawable-nodpi/mascot_struggling.png`
- `app/src/main/res/drawable-nodpi/mascot_neutral.png`
- `app/src/main/res/drawable-nodpi/mascot_near_goal.png`
- `app/src/main/res/drawable-nodpi/mascot_goal_reached.png`

如果 Agent 对参考图进行二次加工，请保留本素材包原件，不要覆盖原文件。
