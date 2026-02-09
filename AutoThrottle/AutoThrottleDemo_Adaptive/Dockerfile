FROM tomcat:9.0-jdk17

# Verify JDK version
RUN java -version && javac -version

# Clean default webapps
RUN rm -rf /usr/local/tomcat/webapps/*

# Copy custom server configuration
COPY ./conf/server.xml /usr/local/tomcat/conf/server.xml

# Copy app source to temporary location
COPY ./webapp /tmp/ROOT-src

# Prepare destination directories
RUN mkdir -p /usr/local/tomcat/webapps/ROOT/WEB-INF/classes \
    && mkdir -p /usr/local/tomcat/webapps/ROOT/WEB-INF/lib

# Compile Java classes with proper classpath for JDK 17 compatibility
RUN javac \
    -classpath "/usr/local/tomcat/lib/servlet-api.jar:/tmp/ROOT-src/WEB-INF/lib/concurrency-limits-core-0.0.29.jar:/tmp/ROOT-src/WEB-INF/lib/slf4j-api-1.7.36.jar:/tmp/ROOT-src/WEB-INF/lib/slf4j-simple-1.7.36.jar" \
    -d /usr/local/tomcat/webapps/ROOT/WEB-INF/classes \
    /tmp/ROOT-src/HelloServlet.java \
    /tmp/ROOT-src/ConcurrencyLimiterFilter.java

# Copy deployment artifacts (web.xml + libs)
RUN cp /tmp/ROOT-src/WEB-INF/web.xml /usr/local/tomcat/webapps/ROOT/WEB-INF/ \
    && cp /tmp/ROOT-src/WEB-INF/lib/*.jar /usr/local/tomcat/webapps/ROOT/WEB-INF/lib/

EXPOSE 8080
