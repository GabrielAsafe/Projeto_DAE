#!/bin/sh

set -e

./mvnw clean compile
make up
make deploy

echo "Espera o WildFly terminar o deployment."