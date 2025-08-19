
classes="Framework-Spring"
archive="${classes}.jar"
rm -rf Framework-Spring

for file in src/*; do
     find . -name "*.java" -exec javac -parameters -cp .:/Users/admin/Documents/cours/S4/Mrnaina/framework/lib/servlet-api.jar -d  $classes {} +
done

jar cf $archive -C Framework-Spring/ .
rm -R Framework-Spring
