package com.example.perf;

import com.example.perf.scenarios.ProxyScenarios;

public class ProxyApiSimulation extends BaseSimulation {

    {
        setUp(injectLoad(ProxyScenarios.mixedLoadScenario()))
                .protocols(httpProtocol)
                .assertions(defaultAssertions());
    }
}
