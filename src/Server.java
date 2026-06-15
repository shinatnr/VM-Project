import java.io.*;
import java.net.*;
import java.util.*;

public class Server {

    public static void main(String[] args) throws Exception {
        ServerSocket server = new ServerSocket(7070);
        System.out.println("Server started on port 7070...");

        while (true) {
            Socket socket = server.accept();

            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            OutputStream out = socket.getOutputStream();

            String requestLine = in.readLine();
            String query = "";
            if (requestLine != null && requestLine.startsWith("GET")) {
                int qIdx = requestLine.indexOf('?');
                int spaceIdx = requestLine.indexOf(' ', qIdx);
                if (qIdx != -1 && spaceIdx != -1) {
                    query = requestLine.substring(qIdx + 1, spaceIdx);
                }
            }

            int hosts = Integer.parseInt(getValue(query, "hosts"));
            int capacity = Integer.parseInt(getValue(query, "capacity"));
            int vms = Integer.parseInt(getValue(query, "vms"));
            int vmSize = Integer.parseInt(getValue(query, "vmsize"));

            String result = "";

            // FIRST FIT
            result += "=== FIRST FIT ===\n";
            int[] hostCap = new int[hosts];
            Arrays.fill(hostCap, capacity);

            for (int i = 0; i < vms; i++) {
                boolean allocated = false;
                for (int j = 0; j < hosts; j++) {
                    if (hostCap[j] >= vmSize) {
                        hostCap[j] -= vmSize;
                        result += "VM " + i + " → Host " + j + "\n";
                        allocated = true;
                        break;
                    }
                }
                if (!allocated) {
                    result += "VM " + i + " → Not Allocated\n";
                }
            }

            // WORST FIT
            result += "\n=== WORST FIT ===\n";
            int[] hostCap2 = new int[hosts];
            Arrays.fill(hostCap2, capacity);

            for (int i = 0; i < vms; i++) {
                int maxIndex = -1;

                for (int j = 0; j < hosts; j++) {
                    if (hostCap2[j] >= vmSize) {
                        if (maxIndex == -1 || hostCap2[j] > hostCap2[maxIndex]) {
                            maxIndex = j;
                        }
                    }
                }

                if (maxIndex != -1) {
                    hostCap2[maxIndex] -= vmSize;
                    result += "VM " + i + " → Host " + maxIndex + "\n";
                } else {
                    result += "VM " + i + " → Not Allocated\n";
                }
            }

            // ANALYSIS
            result += "\n=== ANALYSIS ===\n";
            result += "Worst Fit gives better load balancing.";

            String response = "HTTP/1.1 200 OK\r\n" +
                    "Content-Type: text/plain\r\n" +
                    "Access-Control-Allow-Origin: *\r\n" +
                    "\r\n" +
                    result;

            out.write(response.getBytes());
            out.flush();
            socket.close();
        }
    }

    public static String getValue(String req, String key) {
        int index = req.indexOf(key + "=");
        if (index == -1)
            return "0";

        int start = index + key.length() + 1;
        int end = req.indexOf("&", start);
        if (end == -1)
            end = req.length();

        return req.substring(start, end);
    }
}