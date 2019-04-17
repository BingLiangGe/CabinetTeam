#!/bin/bash
mvn -Dmaven.test.skip=true clean install -P ean
read -p "Press any key to continue." var

