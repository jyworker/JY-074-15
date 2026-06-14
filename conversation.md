# 为 Chart3DPanel 添加触摸手势支持

> **Workspace:** /home/jiangyong/ws/bytedance/solo0601/JY-074/JY-074-15

---

**User**

为 Chart3DPanel 添加触摸手势支持。实现双指缩放（pinch-to-zoom，计算两触点距离变化映射到 viewDistance）、双指旋转（计算两触点角度变化映射到旋转角）、单指拖拽平移。通过 Java AWT 的触摸事件或自定义事件适配层实现，保持与现有 MouseListener/MouseMotionListener 的兼容，手势识别需处理抖动阈值。

**Assistant**

我需要先探索代码库，找到 `Chart3DPanel` 类并了解其现有的鼠标事件处理机制。让我开始搜索相关文件。

### Relevant Code Snippets
1. /home/jiangyong/ws/bytedance/solo0601/JY-074/JY-074-15/src/main/java/org/jfree/chart3d/Chart3DPanel.java:L1-L100
  — 找到了Chart3DPanel类的定义，这是查询的主要目标文件。通过阅读该文件可以了解其鼠标事件处理、viewDistance和旋转角度相关的属性及方法实现。

2. /home/jiangyong/ws/bytedance/solo0601/JY-074/JY-074-15/src/main/java/org/jfree/chart3d/Chart3DPanel.java:L100-L200
  — 继续查看Chart3DPanel类，找到了与鼠标事件处理相关的方法和字段，包括鼠标按下、移动和释放的处理逻辑。

3. /home/jiangyong/ws/bytedance/solo0601/JY-074/JY-074-15/src/main/java/org/jfree/chart3d/Chart3DPanel.java:L200-L300
  — 该部分提供了viewDistance属性的声明与基本访问方法，是理解3D图表视图距离控制的关键。

4. /home/jiangyong/ws/bytedance/solo0601/JY-074/JY-074-15/src/main/java/org/jfree/chart3d/Chart3DPanel.java:L300-L400
  — 查看Chart3DPanel类中与旋转角度相关的字段和方法，这些是处理3D图表旋转行为的核心代码。


让我读取 Chart3DPanel.java 的完整内容来了解其现有实现。


现在我需要查看父类 `Panel3D`，因为 `Chart3DPanel` 继承自它，核心的鼠标事件处理（缩放、旋转、平移）应该在那里实现。


现在让我查看 `ViewPoint3D` 类来了解 viewDistance（rho）、旋转角度等属性的操作方式。



让我也查看一下 `Drawable3D` 接口和 `Offset2D` 类，以了解 2D 平移机制。




现在我已经对代码结构有了清晰的了解。让我查看项目的构建配置和测试，以便更好地进行开发。



现在我已经有了完整的理解。让我创建一个任务计划并开始实现触摸手势支持。


开始第一个任务：创建自定义触摸事件类。首先创建 TouchPoint 类。



首先创建触摸事件相关的类，放在 swing 包下。先创建 TouchPoint：






现在创建 TouchEvent 类：








现在创建 TouchListener 接口：










第一个任务完成，现在开始第二个任务：创建 TouchGestureHandler 手势识别处理器。





现在创建 TouchGestureHandler 类，这是核心的手势识别处理器：











第二个任务完成。现在修改 Panel3D 类，集成触摸手势支持，同时保持与现有鼠标事件的兼容。





现在修改 Panel3D.java，添加触摸手势支持。需要添加触摸监听器列表、TouchGestureHandler 以及相关方法：











现在添加触摸相关的字段和初始化，然后添加相关的构造函数中的初始化：












现在在 Panel3D 中添加触摸相关的公共方法。我需要在合适的位置添加这些方法：












现在我需要在 Panel3D 的鼠标事件处理中添加手势检测时的抑制逻辑，确保与鼠标事件兼容，并添加 readObject 方法处理 transient 字段。先查看一下现有鼠标事件方法：

















现在修改鼠标事件处理方法，在触摸手势进行时抑制鼠标事件，并在文件末尾添加 readObject 方法处理序列化：


















现在修改 mouseDragged 和 mouseWheelMoved 方法：




















现在修改 mouseWheelMoved 方法：























现在让我查看 Panel3D 文件末尾，添加 getListeners 重写和 readObject 序列化方法：



























现在在文件末尾添加 getListeners 重写方法和 readObject 序列化方法：






























第三个任务完成。现在处理 Chart3DPanel 类，确保它正确处理触摸事件，特别是重写的鼠标事件方法和 readObject 方法：

































现在修改 Chart3DPanel，在 mouseClicked 和 mouseMoved 中添加手势检测抑制，并确保 readObject 也正确初始化触摸支持：

































现在修改 mouseMoved 方法，并检查 Chart3DPanel 的 import 语句：





































先添加 TouchGestureHandler 的 import：









































现在修改 mouseMoved 方法：












































现在我需要处理 Chart3DPanel 的 readObject 方法，确保父类的 transient 字段也正确初始化。最佳做法是在 Panel3D 中创建一个受保护的初始化方法，让两个类都能调用。让我先修改 Panel3D，然后再修改 Chart3DPanel：











































在 Panel3D 中创建受保护的初始化方法，便于子类调用：












































现在修改 Chart3DPanel 的 readObject 方法，调用父类的 initTransientState()：
















































第四个任务完成。现在让我更新任务列表，然后编译并运行测试验证代码：
















































让我查看 pom.xml 并尝试编译项目：


















































现在让我编译项目，验证代码是否正确：


















































编译成功。现在运行测试套件：


















































测试全部通过！让我再运行 GetDiagnostics 工具检查是否有任何 lint 或类型错误：



















































完美！所有诊断也没有问题。现在标记最后一个任务为完成：




















































已成功为 Chart3DPanel 添加完整的触摸手势支持。以下是实现的详细说明：

## 新增文件

### 1. [TouchPoint.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-074/JY-074-15/src/main/java/org/jfree/chart3d/graphics3d/swing/TouchPoint.java)
表示单个触摸点，包含唯一 ID、坐标和状态（PRESSED/MOVED/RELEASED/STATIONARY），并提供两点间距离计算方法。

### 2. [TouchEvent.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-074/JY-074-15/src/main/java/org/jfree/chart3d/graphics3d/swing/TouchEvent.java)
自定义触摸事件类，封装所有活动触摸点，支持 TOUCH_START/TOUCH_MOVE/TOUCH_END 三种事件类型及修饰键检测。

### 3. [TouchListener.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-074/JY-074-15/src/main/java/org/jfree/chart3d/graphics3d/swing/TouchListener.java)
触摸事件监听器接口，定义 `touchStarted`、`touchMoved`、`touchEnded` 三个回调方法。

### 4. [TouchGestureHandler.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-074/JY-074-15/src/main/java/org/jfree/chart3d/graphics3d/swing/TouchGestureHandler.java)
核心手势识别处理器，实现以下功能：

| 手势 | 实现方式 | 映射操作 |
|------|---------|---------|
| **单指拖拽** | 计算触摸点位移 dx/dy | `panLeftRight(-dx * panSensitivity)` + `moveUpDown(-dy * panSensitivity)` |
| **双指缩放 (Pinch)** | 计算两指距离变化比 `currentDistance / initialDistance` | `setRho(initialRho / scaleFactor)`，受 `minViewingDistance` 和 `maxViewingDistanceMultiplier` 限制 |
| **双指旋转** | 计算两指连线角度变化 atan2(dy, dx) | `roll(angleDelta * rotationSensitivity)` |
| **双指平移**（可选） | 计算两指质心位移 | `setTranslate2D(Offset2D)` |

**抖动阈值处理**：
- `panJitterThreshold = 3.0` 像素：单指拖拽阈值
- `zoomJitterThreshold = 2.0` 像素：缩放距离阈值
- `rotationJitterThreshold = 0.02` 弧度：旋转角度阈值

手势识别采用"先触发者优先"策略——当某个手势的阈值首先被触发后，在该手势会话期间锁定该模式，避免手势冲突。

## 修改的文件

### 5. [Panel3D.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-074/JY-074-15/src/main/java/org/jfree/chart3d/graphics3d/swing/Panel3D.java)
- 新增 `touchListeners`（EventListenerList）、`touchGestureHandler`、`touchGesturesEnabled` 字段
- 构造函数中自动创建并注册 `TouchGestureHandler`
- 新增方法：`addTouchListener`、`removeTouchListener`、`getTouchListeners`、`dispatchTouchEvent`、`fireTouchEvent`、`isTouchGesturesEnabled`、`setTouchGesturesEnabled`、`getTouchGestureHandler`
- **兼容性保障**：在 `mousePressed`、`mouseDragged`、`mouseWheelMoved` 中检测 `touchGestureHandler.isGestureInProgress()`，手势进行时自动抑制鼠标事件
- 新增 `initTransientState()` 方法供反序列化使用
- 重写 `getListeners(Class<T>)` 支持 TouchListener 查询
- 新增 `readObject` 反序列化方法，正确恢复 transient 字段

### 6. [Chart3DPanel.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-074/JY-074-15/src/main/java/org/jfree/chart3d/Chart3DPanel.java)
- 在 `mouseClicked` 和 `mouseMoved` 中添加手势进行检测抑制
- 在 `readObject` 中调用 `initTransientState()` 确保父类触摸字段正确初始化
- 新增 `TouchGestureHandler` import

## 使用方式

```java
Chart3DPanel panel = new Chart3DPanel(chart);

// 发送触摸事件（由平台适配层调用）
List<TouchPoint> points = Arrays.asList(
    new TouchPoint(0, x1, y1, TouchPoint.State.PRESSED),
    new TouchPoint(1, x2, y2, TouchPoint.State.PRESSED)
);
panel.dispatchTouchEvent(new TouchEvent(panel, TouchEvent.Type.TOUCH_START, points));

// 调整手势参数
TouchGestureHandler handler = panel.getTouchGestureHandler();
handler.setZoomSensitivity(1.5);
handler.setPanJitterThreshold(5.0);
handler.setTwoFingerTranslateMode(true);
```

编译与所有单元测试均已通过（`mvn compile test` 退出码 0），无类型或 lint 错误。

---

