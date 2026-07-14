package com.example.perf;

import com.example.perf.config.PerfConfig;
import io.gatling.javaapi.core.Assertion;
import io.gatling.javaapi.core.PopulationBuilder;
import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.core.Simulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;

import static io.gatling.javaapi.core.CoreDsl.global;
import static io.gatling.javaapi.core.CoreDsl.constantConcurrentUsers;
import static io.gatling.javaapi.core.CoreDsl.rampConcurrentUsers;
import static io.gatling.javaapi.http.HttpDsl.http;

public abstract class BaseSimulation extends Simulation {

    protected final HttpProtocolBuilder httpProtocol = http
            .baseUrl(PerfConfig.baseUrl())
            .acceptHeader("application/json")
            .contentTypeHeader("application/json")
            .userAgentHeader("gatling-harness/1.0");

    protected PopulationBuilder injectLoad(ScenarioBuilder scenario) {
        return scenario.injectClosed(
                rampConcurrentUsers(0).to(PerfConfig.users()).during(PerfConfig.rampSeconds()),
                constantConcurrentUsers(PerfConfig.users()).during(PerfConfig.durationSeconds())
        );
    }

    protected Assertion[] defaultAssertions() {
        return new Assertion[]{
                global().successfulRequests().percent().gte(PerfConfig.successRateMin()),
                global().responseTime().percentile(95.0).lt(PerfConfig.p95MaxMs())
        };
    }
}
