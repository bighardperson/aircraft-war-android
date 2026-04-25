package edu.hitsz.network;

import android.content.Context;
import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * NSD (Network Service Discovery) wrapper for LAN room discovery.
 * Host registers a service, Client discovers services.
 */
public class NsdService {
    private static final String SERVICE_TYPE = "_aircraftwar._tcp.";
    private static final String SERVICE_NAME_PREFIX = "AircraftWar-";

    public interface DiscoveryListener {
        void onRoomDiscovered(String roomCode, String hostIp, int port);
        void onDiscoveryStopped();
    }

    public interface RegistrationListener {
        void onServiceRegistered(int port);
        void onRegistrationFailed(String error);
    }

    private final Context context;
    private NsdManager nsdManager;
    private NsdManager.DiscoveryListener discoveryListener;
    private NsdManager.RegistrationListener registrationListener;
    private final List<NsdServiceInfo> discoveredServices = new ArrayList<>();

    public NsdService(Context context) {
        this.context = context;
    }

    /**
     * Start scanning for rooms on the LAN.
     * Returns a list of RoomInfo objects via the callback.
     */
    public void startDiscovery(DiscoveryListener listener) {
        nsdManager = (NsdManager) context.getSystemService(Context.NSD_SERVICE);
        discoveredServices.clear();

        discoveryListener = new NsdManager.DiscoveryListener() {
            @Override
            public void onDiscoveryStarted(String regType) {
            }

            @Override
            public void onServiceFound(NsdServiceInfo serviceInfo) {
                if (serviceInfo.getServiceType().startsWith(SERVICE_TYPE)) {
                    nsdManager.resolveService(serviceInfo, new NsdManager.ResolveListener() {
                        @Override
                        public void onResolveFailed(NsdServiceInfo serviceInfo, int errorCode) {
                        }

                        @Override
                        public void onServiceResolved(NsdServiceInfo serviceInfo) {
                            discoveredServices.add(serviceInfo);
                            String name = serviceInfo.getServiceName();
                            if (name.startsWith(SERVICE_NAME_PREFIX)) {
                                String roomCode = name.substring(SERVICE_NAME_PREFIX.length());
                                String hostIp = serviceInfo.getHost().getHostAddress();
                                int port = serviceInfo.getPort();
                                listener.onRoomDiscovered(roomCode, hostIp, port);
                            }
                        }
                    });
                }
            }

            @Override
            public void onServiceLost(NsdServiceInfo serviceInfo) {
                discoveredServices.remove(serviceInfo);
            }

            @Override
            public void onDiscoveryStopped(String regType) {
                listener.onDiscoveryStopped();
            }

            @Override
            public void onStopDiscoveryFailed(String regType, int errorCode) {
                nsdManager.stopServiceDiscovery(discoveryListener);
            }

            @Override
            public void onStartDiscoveryFailed(String regType, int errorCode) {
                nsdManager.stopServiceDiscovery(discoveryListener);
            }
        };

        try {
            nsdManager.discoverServices(SERVICE_TYPE, NsdManager.PROTOCOL_DNS_SD, discoveryListener);
        } catch (IllegalArgumentException e) {
            // Already discovering
        }
    }

    public void stopDiscovery() {
        if (nsdManager != null && discoveryListener != null) {
            try {
                nsdManager.stopServiceDiscovery(discoveryListener);
            } catch (IllegalArgumentException e) {
                // Not discovering
            }
            discoveryListener = null;
        }
    }

    /**
     * Register this device as a host on the LAN.
     * @param roomCode 4-digit room code
     * @param port TCP port to listen on
     */
    public void registerService(String roomCode, int port, RegistrationListener listener) {
        nsdManager = (NsdManager) context.getSystemService(Context.NSD_SERVICE);

        NsdServiceInfo serviceInfo = new NsdServiceInfo();
        serviceInfo.setServiceName(SERVICE_NAME_PREFIX + roomCode);
        serviceInfo.setServiceType(SERVICE_TYPE);
        serviceInfo.setPort(port);

        registrationListener = new NsdManager.RegistrationListener() {
            @Override
            public void onServiceRegistered(NsdServiceInfo serviceInfo) {
                listener.onServiceRegistered(port);
            }

            @Override
            public void onRegistrationFailed(NsdServiceInfo serviceInfo, int errorCode) {
                listener.onRegistrationFailed("注册失败 (错误码: " + errorCode + ")");
            }

            @Override
            public void onServiceUnregistered(NsdServiceInfo serviceInfo) {
            }

            @Override
            public void onUnregistrationFailed(NsdServiceInfo serviceInfo, int errorCode) {
            }
        };

        try {
            nsdManager.registerService(serviceInfo, NsdManager.PROTOCOL_DNS_SD, registrationListener);
        } catch (IllegalArgumentException e) {
            listener.onRegistrationFailed("注册失败: " + e.getMessage());
        }
    }

    public void unregisterService() {
        if (nsdManager != null && registrationListener != null) {
            try {
                nsdManager.unregisterService(registrationListener);
            } catch (IllegalArgumentException e) {
                // Not registered
            }
            registrationListener = null;
        }
    }
}
