# JavaPaintStudio

用 Java 17、Swing 和 Java2D 实现的桌面绘图与图像标注工具。可以在照片或地图上圈选目标、手写批注，将背景和笔迹一起保存为可继续编辑的工程，也可以直接导出图像。无需第三方 Java 依赖。

![河岸标注示例，椭圆圈出观测点，蜡笔引线连接下方矩形，旁边为毛笔手写标记](examples/河岸标注.png)

[可编辑工程](examples/河岸标注.brushdoc) · [PNG](examples/河岸标注.png) · [JPG](examples/河岸标注.jpg) · [BMP](examples/河岸标注.bmp)

## 快速启动

在 Windows 图形桌面安装 JDK 17，打开 PowerShell 并进入仓库根目录。将 JAVA_HOME 指向 JDK 根目录，或将其 bin 目录加入 PATH。

~~~powershell
.\build.ps1 -Run
~~~

在“文件 → 打开工程”中选择 `examples/河岸标注.brushdoc`。试着选中椭圆工具，按住 Shift 拖出一个正圆。按 Ctrl+Z 撤销，Ctrl+Y 重做，再用“工程另存为”保留自己的版本。

| 操作 | 效果 |
|---|---|
| 选择直线、矩形、椭圆或手写 | 拖动预览，松开后一次提交整笔 |
| 切换铅笔、毛笔或蜡笔 | 同一种图形可换笔触，线宽可设为 1–64，并可选色和半透明 |
| 更换背景布局 | 等比居中保留原图比例，拉伸模式铺满画布 |
| 保存工程或导出 | `.brushdoc` 保留图元、样式、纹理种子和内嵌背景。JPG、BMP、PNG 用于分享合成画面 |

## 编译、打包与测试

~~~powershell
.\build.ps1
.\build.ps1 -Test
# 若在仓库的同级目录放置了 jdk-17，可直接指定
.\build.ps1 -Jdk '..\jdk-17' -Test
# 当 PATH 中的 java 为 17 或更高版本时，可直接打开项目
java -jar .\build\JavaPaintStudio.jar .\examples\河岸标注.brushdoc
~~~

脚本按 `-Jdk`、`JAVA_HOME`、`PATH` 的顺序选择工具。显式指定的目录无效时直接报错。只安装 JRE 无法编译。脚本以 UTF-8 和 `--release 17` 编译，在 `build/` 生成可执行 JAR。若发行版缺少 jar 命令，会用 .NET ZIP 接口写入入口清单并打包。

`-Test` 从新生成的 JAR 启用断言，检查几何与笔触、历史分支、工程往返、损坏文件和导出，再通过 Swing 实际操作画布、保存对话框和菜单。请让窗口自动关闭。终端输出 `All project checks passed.` 即通过。详见[运行与验收](docs/运行与验收.md)。

## 架构

一次拖绘从 `ui` 的鼠标事件开始。`tool` 将事件转换成坐标和手势，松开时创建图元。`command` 记录可撤销操作并更新 `model`。文档通知画布重绘，`render` 按顺序画出背景和图元。`io` 保存工程时写入 XML 和背景资源，导出位图时复用画布渲染器。

源码位于 [src/paint](src/paint)，[check](src/paint/check) 包含验收入口和模型测试，Swing 测试位于 [ui](src/paint/ui)。[系统设计](docs/画笔程序系统设计.md) 说明文件格式、编辑流程与成员分工。

## 14 种设计模式

| 模式 | 实现 | 在程序中的作用 |
|---|---|---|
| 工厂方法 | [DrawingTool](src/paint/tool/DrawingTool.java) | 各工具根据同一组手势参数创建不同图元 |
| 适配器 | [SwingPointerAdapter](src/paint/tool/ToolController.java) | 将鼠标事件转换为工具输入 |
| 桥接 | [Figure](src/paint/model/Figure.java) | 将图形几何与笔触算法分开组合 |
| 装饰器 | [TranslucentBrush](src/paint/render/Brush.java) | 给已有笔形叠加半透明效果 |
| 外观 | [ArtworkFiles](src/paint/io/ArtworkFiles.java) | 统一打开、保存和导出入口 |
| 享元 | [StylePool](src/paint/model/Style.java) | 复用相同的不可变样式 |
| 命令 | [History](src/paint/command/History.java) | 按一次编辑记录撤销与重做 |
| 中介者 | [EditorMediator](src/paint/ui/EditorMediator.java) | 协调菜单、工具栏、画布和状态栏 |
| 备忘录 | [FiguresMemento](src/paint/model/DrawingDocument.java) | 撤销清空时恢复图元顺序 |
| 观察者 | [DrawingDocument](src/paint/model/DrawingDocument.java) | 文档变化时通知界面刷新 |
| 状态 | [GestureState](src/paint/tool/ToolController.java) | 区分空闲移动和拖动预览 |
| 策略 | [Background.Layout](src/paint/model/Background.java) | 切换等比居中和拉伸 |
| 模板方法 | [RasterExporter](src/paint/io/RasterExporter.java) | 共享渲染流程，各格式选择自己的编码方式 |
| 访问者 | [Figure](src/paint/model/Figure.java) | 分别实现图元统计和 XML 写出 |

[模式结构图与说明](docs/模式结构图与说明.md) 给出 UML、方法入口及各模式的取舍。

## 许可证

采用 [MIT 许可证](LICENSE)。使用、修改和分发时请保留版权声明及许可文本。
