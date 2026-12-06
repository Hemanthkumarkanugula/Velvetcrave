<<<<<<< HEAD
# VelvetCrave

A black-and-copper Indian food delivery demo with a Java 21 servlet, JSP menu,
session-based bag, and demo checkout. Prices are in INR. Orders are simulated
and the bag lives in the current session.

## Build on Jenkins

1. Extract under `/home/ubuntu/projects/`, so the repo root is
   `/home/ubuntu/projects/velvetcrave`.
2. Install Git, Maven, and OpenJDK 21 JDK on the Ubuntu build machine.
3. Push this directory to an empty GitHub repo on branch `main`.
4. In Jenkins, create a Pipeline using **Pipeline script from SCM**, choose
   **Git**, enter the repository URL, select `*/main`, and set script path to
   `Jenkinsfile`. Supply a Jenkins SCM credential if the repo is private.
5. Click **Build Now**. Find `velvetcrave.war` under the build's artifacts.

Jenkins creates its own checkout in its job workspace. Maven and Java must be
on the Jenkins build node's PATH. The command is `mvn -B clean verify`.
The pipeline builds and archives the WAR.

## Run the WAR later

On Tomcat 10.1 with Java 21, deploy `target/velvetcrave.war`. Open
`/velvetcrave/` for the menu and `/velvetcrave/health` for the health check.
=======
# Velvetcrave
A modern food ordering web platform designed for browsing curated menus, exploring rich flavors, and satisfying every craving in a few clicks.
>>>>>>> origin/main
