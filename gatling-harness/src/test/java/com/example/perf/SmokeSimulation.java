package com.example.perf;

import com.example.perf.config.PerfConfig;
import com.example.perf.scenarios.ProxyScenarios;

import static io.gatling.javaapi.core.CoreDsl.global;
import static io.gatling.javaapi.core.OpenInjectionStep.atOnceUsers;

public class SmokeSimulation extends BaseSimulation {

    {
        setUp(
                ProxyScenarios.smokeScenario(PerfConfig.smokeIterations())
                        .injectOpen(atOnceUsers(1))
        )
                .protocols(httpProtocol)
                .assertions(
                        global().successfulRequests().percent().is(100.0)
                );
    }
}
