#!/bin/bash

BASE="Distributed-Computing-System-V2"

# Root
mkdir -p $BASE
touch $BASE/pom.xml

############################
# CLIENT MODULE
############################
mkdir -p $BASE/Client/src/main/java/client/{controller,model,view}
mkdir -p $BASE/Client/src/test/java/client
touch $BASE/Client/pom.xml
touch $BASE/Client/src/main/java/client/ClientApp.java
touch $BASE/Client/src/main/java/client/controller/ClientController.java
touch $BASE/Client/src/main/java/client/model/Client.java
touch $BASE/Client/src/main/java/client/TaskQueue.java
touch $BASE/Client/src/main/java/client/view/ClientView.java
touch $BASE/Client/src/test/java/client/ClientControllerTest.java
touch $BASE/Client/src/test/java/client/ClientTest.java

############################
# COMMON MODULE
############################
mkdir -p $BASE/Common/src/main/java/common/{interfaces,model,protocol,utils}
mkdir -p $BASE/Common/src/test/java/common/{model,utils}
touch $BASE/Common/pom.xml
touch $BASE/Common/src/main/java/common/interfaces/ExecutableTask.java
touch $BASE/Common/src/main/java/common/interfaces/JobCoordinator.java
touch $BASE/Common/src/main/java/common/model/Slave.java
touch $BASE/Common/src/main/java/common/model/Task.java
touch $BASE/Common/src/main/java/common/model/TaskFactory.java
touch $BASE/Common/src/main/java/common/model/TaskObserver.java
touch $BASE/Common/src/main/java/common/protocol/NetworkMessage.java
touch $BASE/Common/src/main/java/common/utils/SerializationUtils.java
touch $BASE/Common/src/test/java/common/model/TaskFactoryTest.java
touch $BASE/Common/src/test/java/common/model/TaskTest.java
touch $BASE/Common/src/test/java/common/utils/SerializationUtilsTest.java

############################
# SERVER MODULE
############################
mkdir -p $BASE/Server/src/main/java/server/{controller,model,view}
mkdir -p $BASE/Server/src/test/java/server
touch $BASE/Server/pom.xml
touch $BASE/Server/src/main/java/server/ServerApp.java
touch $BASE/Server/src/main/java/server/controller/ServerController.java
touch $BASE/Server/src/main/java/server/model/Server.java
touch $BASE/Server/src/main/java/server/view/ServerView.java
touch $BASE/Server/src/test/java/server/ServerControllerTest.java
touch $BASE/Server/src/test/java/server/ServerTest.java

############################
# SLAVES MODULE
############################
mkdir -p $BASE/Slaves/src/main/java/slaves/{controller,model,view}
mkdir -p $BASE/Slaves/src/test/java/slaves
touch $BASE/Slaves/pom.xml
touch $BASE/Slaves/src/main/java/slaves/SlaveApp.java
touch $BASE/Slaves/src/main/java/slaves/controller/SlaveController.java
touch $BASE/Slaves/src/main/java/slaves/model/SlaveWorker.java
touch $BASE/Slaves/src/main/java/slaves/view/SlaveView.java
touch $BASE/Slaves/src/test/java/slaves/SlaveControllerTest.java
touch $BASE/Slaves/src/test/java/slaves/SlaveWorkerTest.java

############################
# USERTASKS MODULE
############################
mkdir -p $BASE/UserTasks/src/main/java/tasks
mkdir -p $BASE/UserTasks/src/test/java/tasks
touch $BASE/UserTasks/pom.xml
touch $BASE/UserTasks/src/main/java/tasks/GrayFilter.java
touch $BASE/UserTasks/src/test/java/tasks/GrayFilterTest.java

echo "Structure created successfully ✅"