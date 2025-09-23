#!/bin/bash

echo "=== 运行Java Resources Demo ==="
echo

# 检查jar文件是否存在
JAR_FILE="target/resources-demo-1.0-SNAPSHOT-shaded.jar"

if [ ! -f "$JAR_FILE" ]; then
    echo "错误: 找不到jar文件 $JAR_FILE"
    echo "请先运行构建脚本: ./build.sh"
    exit 1
fi

echo "运行jar包: $JAR_FILE"
echo "----------------------------------------"
java -jar "$JAR_FILE"

echo
echo "=== 运行完成 ==="