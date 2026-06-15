import org.cloudbus.cloudsim.*;
import org.cloudbus.cloudsim.core.CloudSim;

import org.cloudbus.cloudsim.provisioners.PeProvisionerSimple;
import org.cloudbus.cloudsim.provisioners.RamProvisionerSimple;
import org.cloudbus.cloudsim.provisioners.BwProvisionerSimple;

import java.util.*;
public class Main {

    public static void main(String[] args) {

    System.out.println("=== FIRST FIT VM PLACEMENT ===");

    int[] hosts = {2000, 2000, 2000};

    for (int i = 0; i < 5; i++) {
        int host = firstFit(500, hosts);
        System.out.println("VM " + i + " allocated to Host " + host);
    }

    System.out.println("================================");

    // existing code continues...
System.out.println("=== WORST FIT VM PLACEMENT ===");

int[] hosts2 = {2000, 2000, 2000};

for (int i = 0; i < 5; i++) {
    int host = worstFit(500, hosts2);
    System.out.println("VM " + i + " allocated to Host " + host);
}

System.out.println("================================");
// ✅ PERFORMANCE ANALYSIS
System.out.println("\n=== PERFORMANCE ANALYSIS ===");

System.out.println("First Fit:");
System.out.println("- Packs VMs into first available host");
System.out.println("- Faster allocation but may overload hosts");

System.out.println("\nWorst Fit:");
System.out.println("- Distributes VMs across hosts");
System.out.println("- Better load balancing");

System.out.println("\nConclusion:");
System.out.println("Worst Fit provides better load distribution compared to First Fit.");
System.out.println("First Fit is faster but less balanced.");

        try {
            int numUser = 1;
            Calendar calendar = Calendar.getInstance();
            boolean traceFlag = false;

            // Initialize CloudSim
            CloudSim.init(numUser, calendar, traceFlag);

            // Create Datacenter
            Datacenter datacenter0 = createDatacenter("Datacenter_0");

            // Create Broker
            DatacenterBroker broker = new DatacenterBroker("Broker");
            int brokerId = broker.getId();

            // Create VM
            List<Vm> vmList = new ArrayList<>();

            int vmid = 0;
            int mips = 1000;
            long size = 10000;
            int ram = 512;
            long bw = 1000;
            int pesNumber = 1;
            String vmm = "Xen";

            Vm vm = new Vm(vmid, brokerId, mips, pesNumber, ram, bw, size, vmm, new CloudletSchedulerTimeShared());
            vmList.add(vm);

            broker.submitVmList(vmList);

            // Create Cloudlet
            List<Cloudlet> cloudletList = new ArrayList<>();

            int id = 0;
            long length = 40000;
            long fileSize = 300;
            long outputSize = 300;
            UtilizationModel utilizationModel = new UtilizationModelFull();

            Cloudlet cloudlet = new Cloudlet(id, length, pesNumber, fileSize, outputSize,
                    utilizationModel, utilizationModel, utilizationModel);

            cloudlet.setUserId(brokerId);
            cloudletList.add(cloudlet);

            broker.submitCloudletList(cloudletList);

            // Start simulation
            CloudSim.startSimulation();

            List<Cloudlet> newList = broker.getCloudletReceivedList();

            CloudSim.stopSimulation();

            System.out.println("Simulation finished!");
            System.out.println("Cloudlets executed: " + newList.size());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static Datacenter createDatacenter(String name) {

        List<Host> hostList = new ArrayList<>();

        int mips = 1000;
        List<Pe> peList = new ArrayList<>();
        peList.add(new Pe(0, new PeProvisionerSimple(mips)));

        int hostId = 0;
        int ram = 2048;
        long storage = 1000000;
        int bw = 10000;

        hostList.add(new Host(
                hostId,
                new RamProvisionerSimple(ram),
                new BwProvisionerSimple(bw),
                storage,
                peList,
                new VmSchedulerTimeShared(peList)
        ));

        String arch = "x86";
        String os = "Linux";
        String vmm = "Xen";

        double timeZone = 10.0;
        double cost = 3.0;
        double costPerMem = 0.05;
        double costPerStorage = 0.001;
        double costPerBw = 0.0;

        LinkedList<Storage> storageList = new LinkedList<>();

        DatacenterCharacteristics characteristics = new DatacenterCharacteristics(
                arch, os, vmm, hostList, timeZone, cost, costPerMem, costPerStorage, costPerBw
        );

        Datacenter datacenter = null;
        try {
            datacenter = new Datacenter(name, characteristics, new VmAllocationPolicySimple(hostList), storageList, 0);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return datacenter;
    }
    public static int firstFit(int vmSize, int[] hosts) {
    for (int i = 0; i < hosts.length; i++) {
        if (hosts[i] >= vmSize) {
            hosts[i] -= vmSize;
            return i;
        }
    }
    return -1;
}
public static int worstFit(int vmSize, int[] hosts) {
    int index = -1;
    int max = -1;

    for (int i = 0; i < hosts.length; i++) {
        if (hosts[i] >= vmSize && hosts[i] > max) {
            max = hosts[i];
            index = i;
        }
    }

    if (index != -1) {
        hosts[index] -= vmSize;
    }

    return index;
}
}