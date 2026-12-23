# SpringBoot Kotlin & Kafka
</br>
One single kotlin file responsible to send and receive messages from a local kafka instance.

## Run the E2E test

Requires Docker running. Testcontainers starts a real Kafka broker, the test asserts the app's producer and `@KafkaListener` round-trip a message through it.

```
./mvnw -Dtest=KafkaE2ETest test
```

## Run locally

```
docker compose up -d
./mvnw spring-boot:run
curl localhost:8080/
```
