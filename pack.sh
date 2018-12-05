#!/bin/bash
mvn -Dmaven.test.skip=true clean install -P dev
read -p "Press any key to continue." var

