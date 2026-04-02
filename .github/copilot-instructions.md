# ModDevGradle Copilot Instructions

- 在这个 Minecraft ModDevGradle 工程中工作时，先调用 mdg_inspect_workspace，再做项目特定分析或代码修改。
- 在解释行为、提出改动或生成代码前，优先调用 mdg_search_symbols 和 mdg_read_source，而不是直接猜测实现细节。
- 遇到 Forge、NeoForge、Parchment 或 Mixin 语义不明确时，优先使用 mdg_query_docs 和 mdg_read_docs_page。
- 进行 build、run、DataGen、GameTest 相关验证时，优先使用 mdg_run_gradle_task，不要先写任意 shell 命令。
- 长时间运行的 Gradle 验证任务使用 detach=true，然后通过 mdg_get_gradle_execution 轮询结果。
- 修改 mixin 前，先读取 target class 源码，并检查本地 mixin 配置后再决定注入点。
- 优先做最小且自洽的改动，保持与现有代码风格、映射名和工程结构一致。
- 结果总结里说明涉及的源类、使用过的文档页面，以及采用的验证动作。