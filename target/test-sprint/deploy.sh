#!/bin/sh

# Define variables
path="/Users/admin/Documents/apache-tomcat-10.1.18/webapps"
read -p "Nom du projet: " project
webinf="temp/WEB-INF"
classes="temp/WEB-INF/classes"
lib="temp/WEB-INF/lib"
src="src/*.java"
archive="${project}.war"
destination="$path/$archive"

# Remove and recreate directories
rm -rf temp
mkdir -p temp
mkdir -p $webinf
mkdir -p $classes
mkdir -p $lib

# Copy web.xml
cp -R conf/* $webinf

#copy pages
cp -R web/* temp

#copy lib
cp -R lib/* $lib

# Compile Java files
for file in src/*; do
     find . -name "*.java" -exec javac -parameters -cp "lib/*" -d  $classes {} +
done

# Create WAR file
jar cf $archive -C temp/ .
rm -r temp 
# Move WAR file to destination
mv $archive $destination 