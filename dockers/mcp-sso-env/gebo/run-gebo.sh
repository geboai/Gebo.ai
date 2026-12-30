#!/bin/bash
# Starts a Gebo.ai monolith beside the environment: the bootable jar of this repository on port 12997,
# with a database of its own (gebo-ai-ssoenv-tmp) in the Mongo of the development stack, and a JVM
# that trusts the environment's Janssen. Its home, work and log folders are under gebo/run/.
# Build the jar first: mvn package -DskipTests -P bootables,angular-ui -pl gebo.apps.parent/gebo.ai.app
set -euo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"; ENVDIR="$(dirname "$HERE")"; REPO="$(cd "$ENVDIR/../.." && pwd)"
JAVA_HOME_25="${JAVA_HOME_25:-/usr/lib/jvm/java-25-openjdk-amd64}"
RUN="$HERE/run"; mkdir -p "$RUN/home" "$RUN/work" "$RUN/logs"
JAR=$(ls "$REPO"/gebo.apps.parent/gebo.ai.app/target/gebo.ai.app-*-bootable.jar | head -1)
# trust: the JDK's own authorities plus Janssen's self-signed certificate
cp "$JAVA_HOME_25/lib/security/cacerts" "$RUN/truststore.tmp"; chmod u+w "$RUN/truststore.tmp"
"$JAVA_HOME_25/bin/keytool" -importcert -noprompt -alias janssen-idp -file "$ENVDIR/trust/janssen-idp.pem" -keystore "$RUN/truststore.tmp" -storepass changeit >/dev/null 2>&1
mv "$RUN/truststore.tmp" "$RUN/truststore"
MONGO="${MONGO_CONTAINER:-gebo-monolith-mongo-1}"
MU=$(docker inspect "$MONGO" --format '{{range .Config.Env}}{{println .}}{{end}}' | sed -n 's/^MONGO_INITDB_ROOT_USERNAME=//p')
MP=$(docker inspect "$MONGO" --format '{{range .Config.Env}}{{println .}}{{end}}' | sed -n 's/^MONGO_INITDB_ROOT_PASSWORD=//p')
DB=gebo-ai-ssoenv-tmp
# The vector store: the Qdrant of the development stack, where nothing is written while this instance has no
# embedding model. With an embedding model configured give it a Qdrant of its own (QDRANT_PORT, its gRPC port):
# the collection is named after the model and a shared Qdrant would mix the vectors of two installations.
QDRANT_PORT="${QDRANT_PORT:-6334}"
export GEBO_HOME="$RUN/home" GEBO_WORK_DIRECTORY="$RUN/work" GEBO_LOG_BASE="$RUN/logs"
export SPRING_APPLICATION_JSON="{\"server.port\":12997,\"ai.gebo.mongodb.databaseName\":\"$DB\",\"ai.gebo.mongodb.connectionString\":\"mongodb://$MU:$MP@localhost:27017/$DB?authSource=admin\",\"ai.gebo.vectorstore.qdrant.port\":$QDRANT_PORT,\"ai.gebo.opensearch.enabled\":false,\"ai.gebo.neo4j.enabled\":false}"
exec "$JAVA_HOME_25/bin/java" -Dfile.encoding=UTF-8 --add-opens=java.base/java.nio.charset=ALL-UNNAMED --add-modules=jdk.incubator.vector --enable-native-access=ALL-UNNAMED \
  -Xms1g -Xmx3g -Djavax.net.ssl.trustStore="$RUN/truststore" -Djavax.net.ssl.trustStorePassword=changeit -jar "$JAR"
