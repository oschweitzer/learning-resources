---
tags:
  - azure
  - az-900
  - d2-architecture-services
status: to-review
source: microsoft-learn
---

# Compute and networking services

This lesson covers where your code runs in Azure and how it talks to everything else. On the compute side you compare virtual machines, containers, Azure Functions and App Service. On the networking side you learn virtual networks, subnets, peering, Azure DNS, VPN Gateway, ExpressRoute and the difference between public and private endpoints. The exam mostly gives you a scenario and asks which service fits, so focus on what each service is for and where its limits are.

## Exam objectives covered

- Compare compute types, including containers, virtual machines, and functions
- Describe virtual machine options, including Azure virtual machines, Azure Virtual Machine Scale Sets, availability sets, and Azure Virtual Desktop
- Describe the resources required for virtual machines
- Describe application hosting options, including web apps, containers, and virtual machines
- Describe virtual networking, including the purpose of Azure virtual networks, subnets, peering, Azure DNS, Azure VPN Gateway, and ExpressRoute
- Define public and private endpoints

## Comparing compute types

Think of compute options as a scale from "you manage almost everything" to "you only write code".

| Option | Service model | You manage | Billing idea | Good fit |
| --- | --- | --- | --- | --- |
| Virtual machines | IaaS | The OS, patches, installed software and configuration | Per VM size, for the time it runs | Full OS control, custom software, lift and shift |
| Containers (ACI, Container Apps, AKS) | PaaS or managed orchestration | Your container image (and the Kubernetes workloads on AKS) | Per second of CPU and memory on ACI, per node on AKS | Microservices, portable apps, fast start and scale |
| Azure Functions | Serverless | Your function code only | Per execution and memory on serverless plans | Short, event-driven tasks with variable demand |

A VM runs a full operating system that you connect to and maintain. A container is lighter, starts and scales faster, and you don't manage its operating system. A function goes one step further: an event wakes it up, it runs, and the platform releases resources when it finishes.

## Azure virtual machines

Azure Virtual Machines give you a virtualised server as IaaS. You choose the OS and software, and you remain responsible for patching, updates and configuration inside the VM. You can create one quickly from a prebuilt image, which is a template with an OS and sometimes extra software already installed.

Typical reasons to choose a VM:

- You need total control over the operating system.
- You must run custom software that doesn't fit a PaaS service.
- You are doing a lift and shift migration with little or no redesign.
- You need short-lived dev and test machines, or disaster recovery capacity in Azure.

### VM sizes

Sizes are grouped into families by workload, for example B-series (burstable, low cost), D-series (general purpose), E-series (memory optimised), F-series (compute optimised) and N-series (GPU). A name like Standard_D2s_v5 reads as D for the family, 2 vCPUs, s for Premium SSD support and v5 for the hardware generation.

### Resources required for a virtual machine

Creating a VM also creates supporting resources, and by default they go into the same resource group as the VM. Some of them have their own cost.

| Resource | Purpose | Cost note |
| --- | --- | --- |
| Virtual network | Lets the VM communicate with other resources | VNets themselves are free |
| Network interface (NIC) | Connects the VM to the virtual network | No separate charge, but the VM size limits how many NICs you can attach |
| Private IP address, and sometimes a public IP | Communication inside the network and, with a public IP, from the internet | Has its own IP address pricing |
| Network security group (NSG) | Allows or blocks traffic, like opening port 22 for SSH | No extra charge |
| OS disk, plus optional data disks | Storage for the OS and your data | The OS disk is a managed disk billed at normal disk rates (usually 127 GiB) |
| OS licence, in some cases | Right to run the OS | Depends on the number of cores, can be reduced with Azure Hybrid Benefit |

Microsoft recommends keeping data on a separate data disk so you can detach it and attach it to a new VM if the original fails. You also choose a region (called location) and a size, which sets the CPU, memory, storage and network bandwidth.

## Virtual Machine Scale Sets

Azure Virtual Machine Scale Sets let you create and manage a group of identical, load-balanced VMs. The number of instances can grow or shrink automatically based on demand or on a schedule.

- All instances come from the same base image and configuration, which keeps a large fleet consistent.
- Traffic can be spread with Azure Load Balancer (layer 4) or Azure Application Gateway (layer 7).
- A scale set can spread VMs across fault domains or across availability zones. Spreading across zones protects against a datacentre failure.
- A scale set supports up to 1,000 VM instances with Marketplace images or images from Azure Compute Gallery, and 600 with a managed image.
- There is no extra charge for the scale set itself. You pay for the VMs, storage and networking it uses.

Scale sets have two orchestration modes, Uniform and Flexible, and the mode is fixed when you create the scale set.

## Availability sets

An availability set is a logical grouping of VMs that reduces the chance that one hardware failure or one maintenance event takes them all down at once. Azure gives every VM in the set two labels.

- An update domain is a group of VMs that can be restarted together during planned maintenance. Only one update domain is restarted at a time, and it gets 30 minutes to recover before the next one starts.
- A fault domain is a group of VMs that share a power source and network switch. If one fails, VMs in other fault domains keep running.

An availability set can have up to 3 fault domains and 20 update domains, and you can't change these numbers after creation. Two or more VMs in an availability set qualify for the 99.95% VM SLA. The set itself costs nothing.

The Learn module presents availability sets as the standard VM redundancy option. The current product page says Microsoft now recommends Virtual Machine Scale Sets with Flexible orchestration for high availability, and that availability sets don't give the same resilience as availability zones. Availability sets still work and are useful in regions without zones or when you need very low VM-to-VM latency.

| Option | Protects against | Note |
| --- | --- | --- |
| Availability set | Rack-level hardware failure and planned maintenance in one datacentre | 99.95% SLA with two or more VMs |
| Availability zones | Loss of a whole datacentre or zone | Two or more VMs across two or more zones give 99.99% connectivity |
| Second region | Loss of a whole region | You design replication and failover |

## Azure Virtual Desktop

Azure Virtual Desktop is a desktop and app virtualisation service that runs on Azure. Users connect from many kinds of device to Windows 11, Windows 10 or Windows Server desktops hosted in Azure, and apps and data stay in Azure instead of on the device.

- It supports single-session desktops (one user per VM) and multi-session desktops (several users share a VM). Windows 11 and Windows 10 Enterprise multi-session are exclusive to Azure Virtual Desktop.
- You can publish a full desktop or only individual apps with RemoteApp.
- It integrates with Microsoft Entra ID for identity and access.
- You manage only the images and session host VMs. Microsoft runs the gateway and broker roles, and users connect through reverse connections, so you open no inbound ports.

A typical scenario is a team of contractors or shift workers who need the same managed desktop from any location.

## Containers in Azure

Containers package an app with its dependencies and run several isolated workloads on one host. They are lighter than VMs and are designed to be created, scaled out and stopped quickly. Azure supports Docker. Containers fit microservice architectures, where a front end, back end and other parts each run in their own container and scale on their own.

Azure has three main container services for this exam.

| Service | What it is | Choose it when |
| --- | --- | --- |
| Azure Container Instances (ACI) | The fastest and simplest way to run a Linux or Windows container without managing VMs. Starts in seconds, billed per second for the CPU and memory you request. | You need to run a container or small group of containers quickly, like a batch job or a test, without orchestration. |
| Azure Container Apps | A serverless platform for containerised apps. It has built-in ingress, load balancing and autoscaling on HTTP traffic, events, CPU or memory, and most apps can scale to zero. | You run microservices, APIs or background jobs and want scaling without managing Kubernetes. |
| Azure Kubernetes Service (AKS) | Managed Kubernetes. Azure runs the control plane at no cost and you pay for the worker nodes. AKS Automatic manages nodes and upgrades for you, AKS Standard gives full control. | You need full Kubernetes orchestration for a large fleet of containers. |

## Azure Functions

Azure Functions is an event-driven, serverless compute service. You write code, and a trigger (an HTTP request, a timer, a message from another Azure service) starts it. You don't maintain VMs or containers, and the service scales automatically with demand. Functions are a good fit for work that finishes quickly.

Functions are stateless by default, which means each run starts fresh. Durable Functions add state, so a function can track earlier activity and run longer workflows.

### Hosting plans have changed

The Learn module describes the classic serverless model in which you pay only for the CPU time your function uses. The current Azure Functions documentation calls that original Consumption plan a legacy plan (Linux apps on it retire on 30 September 2028) and recommends the Flex Consumption plan for new serverless function apps.

Flex Consumption scales fast to up to 1,000 instances, supports virtual network integration, lets you pick instance memory (512 MB, 2,048 MB or 4,096 MB) and can keep always-ready instances to reduce cold starts. It runs on Linux only and bills on executions, memory while executing and any always-ready instances. The other hosting options are the Premium plan (prewarmed instances, no cold start), the Dedicated plan (runs on an App Service plan at normal App Service rates) and Azure Container Apps.

## Application hosting options

You can host an application on a VM, in containers or on Azure App Service. The more managed the option, the less operational work you do, and the less control you have.

### Azure App Service

App Service is an HTTP-based platform for hosting web apps, REST APIs and mobile back ends without managing the servers underneath. It supports .NET, Java, Node.js, Python and PHP on Windows and Linux, and it can run a custom container. It scales up and out, including automatically, and supports continuous deployment from GitHub Actions or Azure Pipelines with staging slots for safer releases. WebJobs run background programs or scripts alongside a web app. The Learn module groups the app styles as web apps, API apps, WebJobs and mobile apps, all on the same infrastructure.

### Choosing a host

| Need | Pick |
| --- | --- |
| Full control of the OS, custom software or legacy dependencies | Virtual machine |
| Portable packaged app, microservices, independent scaling per component | Containers (ACI, Container Apps or AKS) |
| Website or API in a common language, with minimal infrastructure work | App Service |
| Small piece of code triggered by events, pay only when it runs | Azure Functions |

## Azure virtual networks and subnets

An Azure virtual network (VNet) is your private network in Azure. It lets resources like VMs, web apps and databases talk to each other, to the internet and to your on-premises network.

When you create a VNet you define a private address space. You split that space into subnets and give each subnet part of the range, for example web servers in one subnet and databases in another, with different security rules.

What a VNet gives you:

- Isolation and segmentation, because VNets are isolated from each other unless you connect them.
- Outbound internet access by default. For inbound access you assign a public IP address or use a public load balancer.
- Private communication between Azure resources deployed into the VNet, like VMs, AKS and scale sets. Service endpoints extend the VNet's identity to services like Azure Storage and Azure SQL Database.
- On-premises connectivity through point-to-site VPN, site-to-site VPN or ExpressRoute.
- Traffic filtering with network security groups (rules on source and destination IP, port and protocol) and network virtual appliances (VMs acting as firewalls, for example).
- Routing control through route tables (user-defined routes) and BGP, which override Azure's default routes.

Using a virtual network is free. VNets and subnets span all availability zones in a region, so you don't create one subnet per zone.

## Virtual network peering

Peering connects two VNets so their resources can talk directly, as if they were one network for connectivity purposes.

- Regional peering connects VNets in the same region. Global peering connects VNets in different regions.
- Traffic stays on the Microsoft backbone network. It never crosses the public internet, and no gateway or encryption is needed.
- Within a region, latency between peered VNets is the same as inside a single VNet.
- You can peer VNets in different subscriptions and even different Microsoft Entra tenants.
- Peering is not transitive. If A is peered with B and B with C, A can't reach C through B unless you add a network virtual appliance or gateway in a hub.
- A common design is hub and spoke, where shared services like a VPN gateway or firewall sit in a hub VNet and workload VNets peer with it. Gateway transit lets spokes use the hub's VPN or ExpressRoute gateway.
- Peering has a small charge for ingress and egress traffic across the peering.

## Azure DNS

Azure DNS hosts DNS domains on Microsoft's global infrastructure, so you manage DNS records with the same credentials, APIs, tools and billing as your other Azure services.

- It uses anycast, so the nearest available DNS server answers each query.
- It is built on Azure Resource Manager, so Azure RBAC, activity logs and resource locks protect your zones and records.
- Azure Private DNS resolves names inside your virtual networks with your own domain names, without running your own DNS servers.
- Alias records point to an Azure resource like a public IP address, a Traffic Manager profile or a CDN endpoint, and update automatically if the resource's IP changes.
- You can't buy a domain name through Azure DNS. You buy it from App Service domains or a third-party registrar, then host its records in Azure DNS.

The wider Azure DNS family also includes Azure DNS Private Resolver for hybrid name resolution and Azure Traffic Manager for DNS-based load balancing.

## Azure VPN Gateway

A VPN sends traffic through an encrypted tunnel across an untrusted network, usually the internet. Azure VPN Gateway is a type of virtual network gateway that you deploy in a dedicated subnet of your VNet.

### Connection types

| Connection | Connects | Notes |
| --- | --- | --- |
| Site-to-site (S2S) | An on-premises VPN device to the Azure VPN gateway | IPsec/IKE tunnel over the internet |
| Point-to-site (P2S) | A single computer (at home or at a conference) to the VNet | Uses OpenVPN, IKEv2 or SSTP. Needs a route-based gateway |
| VNet-to-VNet | One Azure VNet to another through their VPN gateways | IPsec/IKE tunnel |

The Learn module states you can deploy only one VPN gateway per VNet, but one gateway can connect to many sites and VNets. All tunnels on a gateway share its bandwidth.

### VPN types

When you create the gateway you choose policy-based or route-based. A policy-based gateway uses static lists of IP addresses to decide which traffic goes through each tunnel. In the current SKU table only Basic offers it, with one S2S tunnel and no P2S. A route-based gateway uses routing (static or BGP) to pick the tunnel. It is the preferred type and is required for VNet-to-VNet, point-to-site, multisite connections and coexistence with an ExpressRoute gateway.

### SKUs and availability

The SKU sets tunnels, throughput and features. Basic (100 Mbps, max 10 S2S tunnels, no BGP) is for dev/test only. For new gateways Microsoft now recommends the zone-redundant AZ SKUs, from VpnGw1AZ (650 Mbps benchmark) up to Generation2 VpnGw5AZ (10 Gbps benchmark, up to 100 S2S tunnels). The non-AZ VpnGw1 to VpnGw5 SKUs are being migrated and shouldn't be used for new gateways, which goes further than the Learn module's description of zone redundancy as an option. Beyond 100 S2S tunnels, Microsoft points to Azure Virtual WAN.

A gateway runs as two instances in active/standby by default. If the active instance fails, the standby takes over, typically within a few seconds for planned maintenance and within 90 seconds for unplanned disruption. With BGP you can run active/active instead. A site-to-site VPN can also be a failover path for an ExpressRoute circuit.

You pay an hourly compute cost per gateway plus egress data transfer. Traffic between VNets in the same region is free.

## Azure ExpressRoute

ExpressRoute extends your on-premises network into the Microsoft cloud over a private connection provided through a connectivity partner. The connection is called an ExpressRoute circuit. Traffic doesn't cross the public internet, so ExpressRoute gives more reliability, faster speeds, more consistent latency and higher security than internet connections. It connects to Azure and Microsoft 365, although Microsoft recommends ExpressRoute for Microsoft 365 only in specific scenarios.

### Connectivity models

| Model | How it works |
| --- | --- |
| CloudExchange colocation | Your equipment is in a colocation facility with a cloud exchange, and you get virtual cross-connections to Microsoft |
| Point-to-point Ethernet | A dedicated Ethernet link from your datacentre or office to Microsoft |
| Any-to-any (IPVPN) | Your existing MPLS WAN is connected to Microsoft, so Azure looks like another branch office |
| ExpressRoute Direct | You connect straight into Microsoft's network at a peering location, with dual 10, 100 or 400 Gbps ports |

### Features to know

- Routing between your network and Microsoft uses BGP.
- Each circuit has two connections to two Microsoft Enterprise Edge routers for built-in redundancy. For maximum resiliency Microsoft recommends two circuits in two peering locations.
- A standard circuit reaches all regions in the same geopolitical region. The ExpressRoute Premium add-on extends this to every region worldwide, except national clouds.
- ExpressRoute Global Reach links your own on-premises sites to each other through their circuits over the Microsoft network.
- Circuit bandwidths range from 50 Mbps to 10 Gbps, and billing is either unlimited data or metered data (outbound charged per GB).

One correction to the Learn module: it credits Global Reach with global connectivity to all regions. The current ExpressRoute documentation gives that role to the Premium add-on. The Learn module also notes that DNS queries, certificate revocation list checks and Azure Content Delivery Network requests still use the public internet even with ExpressRoute.

| | VPN Gateway | ExpressRoute |
| --- | --- | --- |
| Path | Encrypted tunnel over the public internet | Private connection through a provider, not over the internet |
| Typical use | Remote users, small sites, dev/test, small to medium production | Large or critical workloads needing predictable latency and high throughput |
| Setup | Needs an on-premises VPN device (S2S) or a VPN client (P2S) | Needs a connectivity provider or ExpressRoute Direct |

## Public and private endpoints

The study guide asks you to define the two terms.

- A public endpoint has a public IP address and can be reached from anywhere on the internet.
- A private endpoint lives inside a virtual network and has a private IP address from that VNet's address space.

In current Azure documentation, a private endpoint is a network interface with a private IP from your VNet that connects you to a service powered by Azure Private Link. It effectively brings the service into your virtual network. Examples of target services are Azure Storage, Azure Cosmos DB, Azure SQL Database and your own services published with Private Link service.

What you should know about private endpoints:

- Traffic from your VNet to the service stays on the Microsoft backbone network.
- The endpoint maps to one specific resource, like one storage account, and access to any other resource in that service is blocked. This limits data leakage.
- Clients in peered VNets and in on-premises networks connected by VPN or ExpressRoute can use it too.
- DNS must resolve the service's usual name to the private IP, normally through Azure Private DNS zones.
- Creating a private endpoint doesn't automatically block public access to the service. You turn off public network access separately.

Don't confuse private endpoints with service endpoints. A service endpoint lets you restrict a service, like a storage account, to traffic from your VNet, but the service is still reached on its public endpoint. A private endpoint gives the service a private IP inside your VNet.

## Coming from AWS

These mappings come from Microsoft's "Azure for AWS professionals" compute and networking pages.

| AWS | Azure |
| --- | --- |
| EC2 instance types | Azure Virtual Machines and VM sizes |
| Auto Scaling | Virtual Machine Scale Sets, App Service autoscaling |
| Elastic Beanstalk | Azure App Service |
| Lambda | Azure Functions |
| Fargate | Azure Container Instances, Azure Container Apps |
| ECS | Azure Container Apps |
| EKS | Azure Kubernetes Service (AKS) |
| VPC | Virtual Network |
| VPC peering | Virtual network peering |
| Site-to-Site VPN | VPN Gateway |
| Direct Connect | ExpressRoute |
| Route 53 | Azure DNS (records) plus Traffic Manager (DNS-based routing) |
| PrivateLink, VPC endpoints | Azure Private Link, private endpoints |

The biggest difference for an AWS user is subnet placement. In AWS a subnet belongs to one Availability Zone. In Azure a subnet is regional and spans all zones in the region. Like VPC peering, Azure peering is not transitive.

## Exam tips

- "Run a container with no orchestration, as fast as possible" points to Azure Container Instances. "Orchestrate many containers with Kubernetes" points to AKS.
- If the scenario stresses full control of the operating system or installing custom software, the answer is a virtual machine, not App Service.
- Scale sets are about many identical VMs and automatic scaling. Availability sets are about spreading VMs across fault and update domains, and they don't scale anything.
- A VM needs a virtual network and subnet, a NIC, an IP address, an NSG and disks. Know which of them have their own cost.
- Choose VPN Gateway when the scenario says encrypted traffic over the internet, and ExpressRoute when it says private connection that doesn't use the public internet.
- Point-to-site is one device connecting to Azure. Site-to-site is a whole on-premises network.
- Azure DNS hosts and manages DNS records but can't register or sell domain names.
- Peering traffic stays on the Microsoft backbone and is not transitive. Global peering connects VNets in different regions.

## Check yourself

1. A company runs a legacy application that needs a specific Windows registry tweak, a custom agent and full administrator access to the OS. Which compute option fits best?
   <details><summary>Answer</summary>An Azure virtual machine. It is the option that gives total control of the operating system and lets you install custom software.</details>
2. Traffic to a shop's website triples every weekend. They want identical web server VMs to be added on Friday and removed on Monday automatically, behind a load balancer. What should they use?
   <details><summary>Answer</summary>A Virtual Machine Scale Set. It manages identical, load-balanced VMs and can scale on a schedule or on demand.</details>
3. You need to process uploaded images whenever a file arrives in a storage account. Each run takes a few seconds and uploads are irregular. Which service and plan does Microsoft recommend for a new app?
   <details><summary>Answer</summary>Azure Functions on the Flex Consumption plan, the recommended serverless plan for new function apps. It is event-driven and scales with demand.</details>
4. A team of 50 contractors needs the same managed Windows desktop from personal laptops, and the company doesn't want data stored on those laptops. Which service fits?
   <details><summary>Answer</summary>Azure Virtual Desktop. Desktops and apps run in Azure, users connect from any device, and data stays in Azure-hosted sessions.</details>
5. Two VNets, one in West Europe and one in East US, must communicate privately without traffic going over the internet. What do you configure?
   <details><summary>Answer</summary>Global virtual network peering. Traffic between peered VNets stays on the Microsoft backbone network.</details>
6. Your company needs a connection between its datacentre and Azure with predictable latency and no traffic over the public internet. Which service should you use, and what is a cheaper fallback path if it fails?
   <details><summary>Answer</summary>ExpressRoute for the private connection. A site-to-site VPN through VPN Gateway can be configured as a failover path over the internet.</details>
7. A developer working from home needs to reach VMs on a private VNet. Nobody else in the company needs access. Which VPN Gateway connection type fits?
   <details><summary>Answer</summary>Point-to-site. It connects a single device to the VNet through an encrypted tunnel, and it requires a route-based gateway.</details>
8. You create a private endpoint for a storage account in your VNet. A colleague says the storage account is now unreachable from the internet. Is that correct?
   <details><summary>Answer</summary>Not necessarily. A private endpoint gives the storage account a private IP in your VNet, but it doesn't automatically disable public network access. You must turn off public access separately.</details>

## Sources

- https://learn.microsoft.com/en-us/credentials/certifications/resources/study-guides/az-900
- https://learn.microsoft.com/training/modules/describe-azure-compute-networking-services/
- https://learn.microsoft.com/training/modules/describe-azure-compute-networking-services/1-introduction
- https://learn.microsoft.com/training/modules/describe-azure-compute-networking-services/2-virtual-machines
- https://learn.microsoft.com/training/modules/describe-azure-compute-networking-services/4-virtual-desktop
- https://learn.microsoft.com/training/modules/describe-azure-compute-networking-services/5-containers
- https://learn.microsoft.com/training/modules/describe-azure-compute-networking-services/6-functions
- https://learn.microsoft.com/training/modules/describe-azure-compute-networking-services/7-describe-application-hosting-options
- https://learn.microsoft.com/training/modules/describe-azure-compute-networking-services/14-summary
- https://learn.microsoft.com/training/modules/describe-azure-networking-services/1-introduction
- https://learn.microsoft.com/training/modules/describe-azure-networking-services/2-virtual-network
- https://learn.microsoft.com/training/modules/describe-azure-networking-services/3-virtual-private-networks
- https://learn.microsoft.com/training/modules/describe-azure-networking-services/4-expressroute
- https://learn.microsoft.com/training/modules/describe-azure-networking-services/5-domain-name-system
- https://learn.microsoft.com/azure/virtual-machines/overview
- https://learn.microsoft.com/azure/virtual-machines/availability-set-overview
- https://learn.microsoft.com/azure/virtual-machine-scale-sets/overview
- https://learn.microsoft.com/azure/virtual-desktop/overview
- https://learn.microsoft.com/azure/container-instances/container-instances-overview
- https://learn.microsoft.com/azure/container-apps/overview
- https://learn.microsoft.com/azure/aks/what-is-aks
- https://learn.microsoft.com/azure/azure-functions/functions-scale
- https://learn.microsoft.com/azure/app-service/overview
- https://learn.microsoft.com/azure/virtual-network/virtual-networks-overview
- https://learn.microsoft.com/azure/virtual-network/virtual-network-peering-overview
- https://learn.microsoft.com/azure/dns/dns-overview
- https://learn.microsoft.com/azure/vpn-gateway/vpn-gateway-about-vpngateways
- https://learn.microsoft.com/azure/vpn-gateway/about-gateway-skus
- https://learn.microsoft.com/azure/expressroute/expressroute-introduction
- https://learn.microsoft.com/azure/expressroute/expressroute-connectivity-models
- https://learn.microsoft.com/azure/private-link/private-endpoint-overview
- https://learn.microsoft.com/azure/private-link/private-link-overview
- https://learn.microsoft.com/azure/architecture/aws-professional/compute
- https://learn.microsoft.com/azure/architecture/aws-professional/networking
