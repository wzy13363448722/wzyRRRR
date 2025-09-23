# 提交到GitHub的完整命令

## 🚀 方法1：创建新的GitHub仓库（推荐）

### 步骤1：在GitHub上创建新仓库
1. 访问 https://github.com/new
2. 仓库名称：`java-resources-image-copier`
3. 描述：`Java图片资源复制工具 - 跨平台兼容，Windows环境优化`
4. 选择 Public 或 Private
5. **不要**初始化README、.gitignore或License（我们已经有了）
6. 点击 "Create repository"

### 步骤2：本地Git初始化和提交
在项目根目录运行以下命令：

```bash
# 初始化Git仓库
git init

# 添加所有文件
git add .

# 首次提交
git commit -m "feat: 初始版本 - Java图片资源复制工具

✨ 主要特性:
- 跨平台兼容（Windows/Linux/macOS）
- Windows环境特别优化，解决从target路径读取文件的问题
- 智能策略选择，自动检测环境
- 多ClassLoader保险机制
- 支持多种图片格式（PNG/JPG/GIF/BMP/WebP/SVG）

📦 包含组件:
- ResourceImageCopier: 统一API接口
- ImageCopyUtils: 核心实现工具类  
- ResourceUtils: 资源文件读取工具类

🧪 测试和文档:
- 完整的单元测试
- 详细的使用文档和示例
- GitHub集成配置（CI/CD, Issue模板等）

🎯 解决问题:
- Windows环境下从target路径读取文件 → 多ClassLoader策略
- jar包环境下资源访问困难 → 智能路径处理
- 跨平台兼容性问题 → 统一API和自适应策略"

# 设置远程仓库（替换为您的GitHub用户名和仓库名）
git remote add origin https://github.com/yourusername/java-resources-image-copier.git

# 设置主分支名称
git branch -M main

# 推送到GitHub
git push -u origin main
```

## 🔄 方法2：添加到现有项目

如果您要将代码添加到现有的Java项目中：

```bash
# 进入您的现有项目目录
cd /path/to/your-existing-project

# 创建新分支
git checkout -b feature/add-image-copy-utils

# 复制核心文件到您的项目结构中
# 注意：需要根据您的包结构调整路径
mkdir -p src/main/java/com/yourpackage/utils
cp /path/to/ResourceImageCopier.java src/main/java/com/yourpackage/utils/
cp /path/to/ImageCopyUtils.java src/main/java/com/yourpackage/utils/
cp /path/to/ResourceUtils.java src/main/java/com/yourpackage/utils/

# 修改文件中的包名
# 将 package com.example.imagecopier; 改为 package com.yourpackage.utils;

# 添加文件
git add .

# 提交变更
git commit -m "feat: 添加图片资源复制工具

- 添加ResourceImageCopier统一API接口
- 添加ImageCopyUtils核心实现（包含Windows优化）
- 添加ResourceUtils资源读取工具
- 支持跨平台图片复制功能
- 解决Windows环境下从target路径读取文件的问题

使用方法:
import com.yourpackage.utils.ResourceImageCopier;
int count = ResourceImageCopier.copyImages(\"source@2x\", \"output\");"

# 推送分支
git push origin feature/add-image-copy-utils
```

然后在GitHub上创建Pull Request。

## 📋 验证命令

提交后，验证一切正常：

```bash
# 检查远程仓库
git remote -v

# 检查分支
git branch -a

# 检查提交历史
git log --oneline

# 测试构建
mvn clean compile

# 运行测试
mvn test
```

## 🏷️ 创建第一个Release

在GitHub仓库页面：

1. 点击 "Releases" → "Create a new release"
2. Tag version: `v1.0.0`
3. Release title: `v1.0.0 - 首个正式版本`
4. 描述：

```markdown
## 🎉 首个正式版本发布

### ✨ 主要特性
- 🔧 跨平台兼容（Windows/Linux/macOS）
- 🖥️ Windows环境特别优化
- 🎯 智能策略选择
- 🛡️ 多重保险机制
- 📁 支持多种图片格式

### 🚀 使用方法
```java
import com.example.imagecopier.ResourceImageCopier;
int count = ResourceImageCopier.copyImages("source@2x", "output");
```

### 📦 Maven依赖
```xml
<dependency>
    <groupId>com.example</groupId>
    <artifactId>java-resources-image-copier</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 🐛 已知问题
无已知问题

### 📋 下个版本计划
- 添加更多图片格式支持
- 性能优化
- 更多使用示例
```

## 🎯 后续维护

### 创建开发分支
```bash
git checkout -b develop
git push origin develop
```

### 功能开发流程
```bash
# 从develop创建功能分支
git checkout develop
git checkout -b feature/new-feature

# 开发完成后
git add .
git commit -m "feat: 添加新功能"
git push origin feature/new-feature

# 在GitHub创建PR: feature/new-feature → develop
# 合并后，从develop创建PR到main进行发布
```

## 🔍 故障排除

### 如果推送失败
```bash
# 检查远程仓库URL
git remote get-url origin

# 重新设置远程仓库
git remote set-url origin https://github.com/yourusername/java-resources-image-copier.git

# 强制推送（谨慎使用）
git push -f origin main
```

### 如果有冲突
```bash
# 拉取最新代码
git pull origin main

# 解决冲突后
git add .
git commit -m "resolve conflicts"
git push origin main
```

---

**准备好了吗？按照上面的步骤，您的代码很快就会在GitHub上了！** 🚀