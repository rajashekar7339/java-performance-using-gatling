package com.example.perf.scenarios;

import io.gatling.javaapi.core.ChainBuilder;
import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.http.HttpRequestActionBuilder;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static io.gatling.javaapi.core.CoreDsl.StringBody;
import static io.gatling.javaapi.core.CoreDsl.exec;
import static io.gatling.javaapi.core.CoreDsl.feed;
import static io.gatling.javaapi.core.CoreDsl.jsonPath;
import static io.gatling.javaapi.core.CoreDsl.pause;
import static io.gatling.javaapi.core.CoreDsl.percent;
import static io.gatling.javaapi.core.CoreDsl.randomSwitch;
import static io.gatling.javaapi.core.CoreDsl.scenario;
import static io.gatling.javaapi.http.HttpDsl.http;
import static io.gatling.javaapi.http.HttpDsl.status;

public final class ProxyScenarios {

    private ProxyScenarios() {
    }

    private static final Supplier<Iterator<Map<String, Object>>> ORDER_FEEDER = () -> Stream.generate(() -> Map.<String, Object>of(
            "product", "widget-" + UUID.randomUUID(),
            "quantity", ThreadLocalRandom.current().nextInt(1, 10)
    )).iterator();

    private static final Supplier<Iterator<Map<String, Object>>> ECHO_FEEDER = () -> Stream.generate(() -> Map.<String, Object>of(
            "requestId", UUID.randomUUID().toString(),
            "message", "perf-echo-" + UUID.randomUUID(),
            "echoDelayMs", com.example.perf.config.PerfConfig.echoDelayMs()
    )).iterator();

    public static final HttpRequestActionBuilder HEALTH =
            http("Health Check")
                    .get("/health")
                    .check(status().is(200), jsonPath("$.status").is("UP"));

    public static final HttpRequestActionBuilder CREATE_ORDER =
            http("Create Order")
                    .post("/api/orders")
                    .body(StringBody(session ->
                            "{\"product\":\"" + session.getString("product")
                                    + "\",\"quantity\":" + session.getInt("quantity") + "}"))
                    .check(status().is(201), jsonPath("$.id").saveAs("orderId"));

    public static final HttpRequestActionBuilder GET_ORDER =
            http("Get Order")
                    .get(session -> "/api/orders/" + session.getString("orderId"))
                    .check(status().is(200), jsonPath("$.id").is(session -> session.getString("orderId")));

    public static final HttpRequestActionBuilder LIST_ORDERS =
            http("List Orders")
                    .get("/api/orders?limit=20")
                    .check(status().is(200), jsonPath("$").exists());

    public static final HttpRequestActionBuilder ECHO =
            http("Echo Request")
                    .post(session -> "/api/echo?delayMs=" + session.getInt("echoDelayMs"))
                    .header("X-Request-Id", session -> session.getString("requestId"))
                    .body(StringBody(session ->
                            "{\"message\":\"" + session.getString("message") + "\"}"))
                    .check(status().is(200), jsonPath("$.requestId").is(session -> session.getString("requestId")));

    public static final ChainBuilder SMOKE_FLOW = exec(
            HEALTH,
            feed(ORDER_FEEDER),
            CREATE_ORDER,
            GET_ORDER,
            LIST_ORDERS
    );

    public static final ChainBuilder MIXED_FLOW = feed(ORDER_FEEDER).exec(
            randomSwitch().on(
                    percent(40).then(CREATE_ORDER),
                    percent(40).then(CREATE_ORDER, GET_ORDER),
                    percent(15).then(LIST_ORDERS),
                    percent(5).then(HEALTH)
            ),
            pause(1)
    );

    public static final ChainBuilder ECHO_FLOW = feed(ECHO_FEEDER).exec(ECHO, pause(1));

    public static ScenarioBuilder smokeScenario(int iterations) {
        return scenario("Smoke").repeat(iterations).on(SMOKE_FLOW);
    }

    public static ScenarioBuilder mixedLoadScenario() {
        return scenario("Mixed Load").exec(MIXED_FLOW);
    }

    public static ScenarioBuilder echoLatencyScenario() {
        return scenario("Echo Latency").exec(ECHO_FLOW);
    }
}
