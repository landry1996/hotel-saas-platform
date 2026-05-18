package com.toltect.hotelplatform.distribution.infrastructure.channel;

import com.toltect.hotelplatform.distribution.domain.port.out.ChannelConnectivityPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class ChannelAdapterRegistry {

    private final Map<String, ChannelConnectivityPort> adapters;

    public ChannelAdapterRegistry(List<ChannelConnectivityPort> adapters) {
        this.adapters = adapters.stream()
                .collect(Collectors.toMap(ChannelConnectivityPort::providerCode, Function.identity()));
    }

    public ChannelConnectivityPort getAdapter(String providerCode) {
        ChannelConnectivityPort adapter = adapters.get(providerCode);
        if (adapter == null) {
            throw new UnsupportedOperationException(
                    "No connectivity adapter registered for provider: " + providerCode);
        }
        return adapter;
    }

    public boolean hasAdapter(String providerCode) {
        return adapters.containsKey(providerCode);
    }
}
