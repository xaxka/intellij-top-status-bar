package com.xixka.topstatusbar;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.project.ProjectManagerListener;
import org.jetbrains.annotations.NotNull;

/**
 * [仅诊断分支] 2026.3 运行时冒烟测试钩子：正式版中 TopStatusBarManager 由
 * 面板 addNotify（用户把 Top Status Bar 拖入 Main Toolbar）触发构造，CI
 * 冒烟测试里没有人手动加组件——此钩子在项目打开时立即构造 Manager 并装载
 * 全部 17 个状态项，使运行期异常（NoClassDefFound/NoSuchMethod 等）能在
 * 无头 IDE 的 idea.log 中暴露。不合并回 master。
 */
public final class DiagStartupHook implements ProjectManagerListener {

    @Override
    public void projectOpened(@NotNull Project project) {
        ApplicationManager.getApplication().invokeLater(() -> {
            if (project.isDisposed()) {
                return;
            }
            // 构造 + reload 即执行全部 item 的 install/update（后台线程、
            // 消息总线、EP 扫描、StatusBarWidgetSettings 读取全部真实运行）
            TopStatusBarManager.getInstance(project);
        });
    }
}
