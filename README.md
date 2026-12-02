# Java 科学计算器

一个不依赖第三方库的 Java Swing 科学计算器，使用 JDK 17。

## 功能

- 四则运算、括号、取余、幂、正负号
- 三角函数与反三角函数，支持角度制/弧度制
- 自然对数、常用对数、以 2 为底的对数、指数
- 平方根、立方根、绝对值、倒数、阶乘
- `π`、`e`、科学计数法、上次答案 `ANS`
- 键盘 Enter 计算，Esc 清空

## 在 IDEA 中运行

打开本文件夹，等待 JDK 17 配置完成，然后运行：

`src/com/codex/calculator/ScientificCalculator.java`

表达式示例：`sin(30)+sqrt(9)*2^3`、`log(100)+5!`。

## 命令行验证

```powershell
javac -encoding UTF-8 -d out src/com/codex/calculator/*.java
java -cp out com.codex.calculator.ExpressionEvaluatorTest
java -cp out com.codex.calculator.ScientificCalculator
```

## 科幻 3D 界面

- `GameUI.java` 使用 Java2D 绘制动态星空、透视网格、霓虹显示屏和立体按钮。
- 按钮具有悬停辉光、顶部高光、底部阴影和按下沉降效果。
- 界面资源全部由代码绘制，不需要下载图片或第三方 UI 库。
