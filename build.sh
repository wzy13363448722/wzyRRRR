#!/bin/bash

echo "=== Java Resources Demo 构建脚本 ==="
echo

# 清理之前的构建
echo "1. 清理之前的构建..."
mvn clean

echo
echo "2. 编译和打包项目..."
mvn package

echo
echo "3. 检查生成的jar文件..."
ls -la target/*.jar

echo
echo "=== 构建完成 ==="
echo "生成的jar文件:"
echo "- target/resources-demo-1.0-SNAPSHOT.jar (普通jar)"
echo "- target/resources-demo-1.0-SNAPSHOT-shaded.jar (可执行fat jar)"
echo
echo "使用以下命令运行:"
echo "java -jar target/resources-demo-1.0-SNAPSHOT-shaded.jar"