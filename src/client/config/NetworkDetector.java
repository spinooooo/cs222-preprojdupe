package client.config;

import java.net.*;
import java.util.*;

/**
 * Utility class to detect the local IP address of the current system
 */
public class NetworkDetector {

    /**
     * Get the local IP address of this machine
     * Tries to connect to a remote server to detect the local IP being used
     * Falls back to localhost if detection fails
     */
    public static String getLocalIPAddress() {
        try {
            // Try to get the IP by connecting to a public DNS server
            // This doesn't actually establish a connection but determines which local IP would be used
            try (Socket socket = new Socket()) {
                socket.connect(new InetSocketAddress("8.8.8.8", 53), 100);
                String ip = socket.getLocalAddress().getHostAddress();
                if (ip != null && !ip.isEmpty() && !ip.equals("0.0.0.0")) {
                    return ip;
                }
            } catch (Exception e) {
                // Fall through to other methods
            }

            // Fallback: enumerate network interfaces
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface iface = interfaces.nextElement();

                // Skip loopback and down interfaces
                if (iface.isLoopback() || !iface.isUp()) {
                    continue;
                }

                Enumeration<InetAddress> addresses = iface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();

                    // Prefer IPv4 addresses
                    if (addr instanceof Inet4Address) {
                        String ip = addr.getHostAddress();
                        if (ip != null && !ip.isEmpty()) {
                            System.out.println("Detected IP from interface " + iface.getName() + ": " + ip);
                            return ip;
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error detecting IP address: " + e.getMessage());
        }

        // Final fallback
        System.out.println("Could not detect IP, using localhost");
        return "127.0.0.1";
    }

    /**
     * Get the hostname of this machine
     */
    public static String getHostname() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException e) {
            return "unknown";
        }
    }

    /**
     * Get all available IP addresses on this machine
     */
    public static List<String> getAllLocalIPAddresses() {
        List<String> ips = new ArrayList<>();
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface iface = interfaces.nextElement();
                if (!iface.isLoopback() && iface.isUp()) {
                    Enumeration<InetAddress> addresses = iface.getInetAddresses();
                    while (addresses.hasMoreElements()) {
                        InetAddress addr = addresses.nextElement();
                        if (addr instanceof Inet4Address) {
                            ips.add(addr.getHostAddress());
                        }
                    }
                }
            }
        } catch (SocketException e) {
            System.err.println("Error getting all IPs: " + e.getMessage());
        }
        return ips;
    }
}

