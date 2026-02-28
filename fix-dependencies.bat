@echo off
echo 正在清理Maven依赖缓存...
mvn dependency:purge-local-repository -DmanualInclude="io.github.pig-mesh.ai:spring-ai-core,io.github.pig-mesh.ai:spring-ai-openai-spring-boot-starter"

echo.
echo 正在清理项目...
mvn clean

echo.
echo 正在重新编译项目...
mvn compile

echo.
echo 依赖修复完成！如果仍有问题，请检查具体的错误信息。
pause