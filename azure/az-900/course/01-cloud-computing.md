---
tags:
  - azure
  - az-900
  - d1-cloud-concepts
status: to-review
source: microsoft-learn
---

# Cloud computing

This lesson covers the vocabulary that the rest of the exam builds on. You learn what cloud computing is, who is responsible for what, the deployment models (public, private, hybrid and multicloud), how you pay for the cloud, and what serverless means. Domain 1 is worth 25 to 30% of the exam, and many questions in the other domains assume you know these terms.

## Exam objectives covered

- Define cloud computing
- Describe the shared responsibility model
- Define cloud models, including public, private, and hybrid
- Identify appropriate use cases for each cloud model
- Describe the consumption-based model
- Compare cloud pricing models
- Describe serverless

## What cloud computing is

Cloud computing is the delivery of computing services over the internet. Those services include the classic IT building blocks (virtual machines, storage, databases, networking) and newer ones such as Internet of Things (IoT), machine learning and artificial intelligence.

Because the services arrive over the internet, you are not limited by the physical capacity of your own building. If you need more infrastructure quickly, you do not wait months to buy, rack and cable servers. You provision capacity in minutes and release it when you no longer need it.

Microsoft's example is a retail team that adds cloud compute for a seasonal launch and scales down afterwards, instead of buying servers months ahead. The cloud also gives global reach, so you can place services close to users in several regions without building a datacentre in each.

A useful analogy is electricity. You do not build a power station to light your office. You connect to the grid, use what you need and pay for what the meter records. The cloud applies the same idea to servers and software.

## The shared responsibility model

In your own datacentre you own everything: the building, physical security, power, cooling, hardware, operating systems, patches, applications and data. When you move to the cloud, some of that work moves to the provider. The shared responsibility model describes the split.

The split depends on the cloud service type, covered in [lesson 3](03-cloud-service-types.md). The more managed the service, the more the provider takes on. Infrastructure as a service (IaaS) leaves you the most work. Software as a service (SaaS) leaves you the least. Platform as a service (PaaS) sits in between.

The current Azure security documentation gives this matrix:

| Responsibility area | On-premises | IaaS | PaaS | SaaS |
| --- | --- | --- | --- | --- |
| Customer data | Customer | Customer | Customer | Customer |
| Configurations and settings | Customer | Customer | Customer | Customer |
| Identities and users | Customer | Customer | Customer | Customer |
| Client devices | Customer | Customer | Customer | Shared |
| Applications | Customer | Customer | Shared | Shared |
| Network controls | Customer | Customer | Shared | Microsoft |
| Operating system | Customer | Customer | Microsoft | Microsoft |
| Physical hosts | Customer | Microsoft | Microsoft | Microsoft |
| Physical network | Customer | Microsoft | Microsoft | Microsoft |
| Physical datacentre | Customer | Microsoft | Microsoft | Microsoft |

### What always stays with you

Whatever the service type, you keep responsibility for:

- the data you store in the cloud, including how you classify, protect and encrypt it
- the accounts and identities of people, services and devices in your environment
- access management, such as role-based access control, multifactor authentication and Conditional Access policies
- the devices and endpoints that connect to your cloud services (phones, laptops, desktops)

The Learn module lists devices as always yours. The current product documentation is a little more precise. In SaaS, client devices are marked as shared because Microsoft can provide some device management features, but endpoint protection and compliance stay with you.

### What Microsoft always owns

Microsoft is always responsible for the physical datacentre, the physical network and the physical hosts. It also runs the hypervisor (the virtualisation layer under VMs) and, in PaaS and SaaS, the operating system, runtime and middleware.

### What depends on the service type

Operating systems, network controls and applications move from you to Microsoft as you go from IaaS to SaaS. A classic Learn example makes it concrete. If you use a managed cloud SQL database, Microsoft maintains the database engine and you look after the data you put in it. If you install SQL Server on your own virtual machine, you also patch and update the database software.

Identity is a split worth remembering. In PaaS and SaaS, Microsoft runs the authentication platform (for example Microsoft Entra ID), but you still manage your own users, roles and policies.

## Cloud deployment models

A cloud model describes where cloud resources are deployed and who can use them.

### Private cloud

A private cloud is used by a single organisation. It grew out of the traditional datacentre, with IT services delivered on demand but with resources dedicated to one entity. It can sit in your own datacentre or in a dedicated facility off site, possibly run by a third party. You get the most control, but you also pay more and lose some public cloud benefits, because you buy and maintain the hardware yourself.

### Public cloud

A public cloud is built, run and maintained by a third-party provider such as Microsoft. Anyone who wants to buy cloud services can use it. That general availability is the main difference from a private cloud.

### Hybrid cloud

A hybrid cloud combines public and private clouds in one connected environment. Two typical uses are surge capacity (a private cloud bursts into the public cloud for a temporary peak) and placement choice (you decide which workloads stay private, for example for security, compliance or legal reasons, and which go to the public cloud).

### Multicloud

Learn adds a fourth scenario. In a multicloud setup you use two or more public cloud providers. You might pick different features from different providers, or you might be part-way through a migration from one provider to another. Either way, you manage resources and security in more than one environment.

### Comparison and use cases

| Public cloud | Private cloud | Hybrid cloud |
| --- | --- | --- |
| No capital expenditure to scale up | Complete control over resources and security | The most flexibility |
| Apps can be provisioned and removed quickly | Your data is not stored alongside other tenants' data | You choose where each application runs |
| You pay only for what you use | You buy hardware for start-up and maintenance | You control security, compliance and legal requirements |
| You do not have complete control over resources and security | You maintain and update the hardware | |

| Scenario | Model that fits |
| --- | --- |
| A start-up wants to launch fast with no hardware purchase | Public |
| A regulator requires that data never shares hardware with other organisations | Private |
| A firm keeps a customer database on-premises but runs its website in Azure | Hybrid |
| An on-premises system needs extra capacity for a few weeks each year | Hybrid (surge into the public cloud) |
| A company runs workloads on Azure and another public provider | Multicloud |

### Azure services for hybrid and multicloud

Azure Arc extends Azure management to resources outside Azure. It projects servers, virtual machines, Kubernetes clusters and databases running on-premises, at the edge or in other clouds into Azure Resource Manager, so you can manage, govern and secure them with the same Azure tools.

Azure VMware Solution is for organisations already running VMware. It gives you VMware private clouds on dedicated bare-metal Azure hosts, so you can migrate VMware workloads from on-premises and use Azure services next to them. Microsoft manages the private cloud infrastructure and the VMware software.

## The consumption-based model

The cloud uses a consumption-based model. You pay for the IT resources you use and nothing more. You rent compute and storage instead of buying your own datacentre, and you release resources when you are done.

This changes the type of spending:

| Capital expenditure (CapEx) | Operational expenditure (OpEx) |
| --- | --- |
| Up-front spending on physical infrastructure | Ongoing spending on services over time |
| Servers, network hardware, datacentre space | Cloud services billed as you consume them |
| Typical of an on-premises datacentre | How cloud computing is classified |

The benefits Microsoft lists are no up-front hardware costs, no idle capacity bought "just in case", and the ability to add resources when demand rises and release them when it falls.

Capacity planning shows why this matters. On-premises you estimate demand in advance. Overestimate and hardware sits idle. Underestimate and performance suffers until you buy and install more. In the cloud you add VMs when demand rises and remove them when it drops, so you pay for actual use.

## Comparing cloud pricing models

The Learn module describes pay-as-you-go. The exam objective says "compare", so you should also know the discount options Azure offers on top of it. The details below come from the current Azure pricing and Cost Management documentation.

| Model | How it works | Best for |
| --- | --- | --- |
| Pay-as-you-go | Pay only for what you use. No up-front commitment and you can cancel at any time. | New, unpredictable or short-lived workloads |
| Azure Reservations | Commit to a specific resource (for example a VM size in a region) for one or three years. Discount of up to 72% compared with pay-as-you-go. | Stable workloads that run continuously and won't change size or region |
| Azure savings plan | Commit to a fixed spend per hour for one or three years. The discount applies automatically to eligible usage across services and regions. | Steady overall spend on workloads that change shape or move between regions |
| Azure Spot Virtual Machines | Use Azure's unused capacity at a large discount. Azure can evict the VM when it needs the capacity back. | Interruptible work such as batch jobs, dev/test and large compute jobs |
| Azure Hybrid Benefit | Covers licence costs that reservations and savings plans leave out, such as the software cost of Windows VMs and SQL Database. | Cutting the licence part of the bill on top of a reservation or savings plan |

Some details the exam may test:

- Reservations and savings plans are billing discounts only. They don't change how your resources run, and the discount applies automatically to matching usage after purchase.
- You can pay for a reservation or a savings plan up front or monthly, and the total cost is the same.
- Reservations can be exchanged for another reservation of the same type, and refunds are possible up to 50,000 USD in a rolling 12-month window. Savings plans can't be cancelled or refunded.
- With a savings plan, any hourly commitment you don't use in a given hour expires. It doesn't roll over. Usage above the commitment is billed at pay-as-you-go rates.
- Microsoft's guidance is to right-size first, then use reservations for stable workloads (deeper discounts when fully used) and savings plans for dynamic ones.
- Spot VMs come with no SLA. Azure gives 30 seconds' notice before eviction. The default eviction policy is Deallocate, and you can choose Delete instead so you stop paying for the disks.

The Azure free account is an entry point rather than a pricing model. New customers get a 200 USD credit for 30 days and some free services, then move to pay-as-you-go.

## Serverless

Serverless does not mean there are no servers. Your code still runs on a server, but the provider manages that server, including provisioning, patching, scaling and capacity. You write the code or design the workflow, and the platform runs it when something triggers it.

Its main characteristics are:

- Serverless apps are event-driven. A function or workflow runs in response to a trigger, such as an HTTP request, a new file in Blob Storage, a message on a queue or a timer.
- The platform scales automatically, out when events increase and back in when they drop, often down to zero.
- Billing is based on usage. If nothing runs, you typically pay nothing.
- Functions suit small, short, single-purpose jobs, such as sending an email from a queue or resizing an uploaded image.

The two core serverless services in Azure are:

- Azure Functions, which runs pieces of code in languages like C#, Java, JavaScript, PowerShell and Python, and bills you only while your code runs. The Flex Consumption plan is the recommended serverless hosting plan for new apps and can scale out to 1,000 instances.
- Azure Logic Apps, which lets you build automated workflows in a visual designer. Each workflow starts with a trigger and then runs actions, and you can connect to other services through more than 1,400 prebuilt connectors without writing code.

The main trade-off is the cold start. When an app has scaled to zero, the first request waits while the platform provisions an instance. Plans with always-ready or prewarmed instances reduce this delay.

Serverless sits at the far end of the responsibility scale, where you manage only your code or workflow logic. One Microsoft architecture guide calls it its own service model, while the shared responsibility docs list Azure Functions under PaaS. Either way, it is the most managed way to run your own code.

Some older Microsoft material says Azure Functions times out after 5 minutes by default. That figure belongs to the legacy Consumption plan. The current hosting docs give a 30-minute default for the recommended Flex Consumption plan.

## Coming from AWS

Microsoft's "Azure for AWS professionals" pages map these ideas closely:

| AWS | Azure |
| --- | --- |
| AWS Lambda | Azure Functions (serverless, event-driven, pay per execution, automatic scaling) |
| AWS Step Functions | Azure Logic Apps or Durable Functions |
| AWS Outposts | Azure Local (on-premises hardware managed from the cloud) |
| AWS Systems Manager for non-AWS resources | Azure Arc |
| AWS account | Azure subscription |

On-demand VMs bill per second on both platforms. Azure Local provides cloud-managed hardware on site, while Azure Arc extends Azure management to servers and clusters you already run elsewhere.

## Exam tips

- If a question says "you are always responsible for", look for data, identities and accounts, or access management. Devices are yours too, although the current docs mark them as shared in SaaS. In the cloud, physical hosts, the physical network and the datacentre are always Microsoft's job.
- The exam treats "move from CapEx to OpEx" as a benefit of the cloud. The consumption-based model is OpEx.
- Hybrid is the answer when a scenario keeps something on-premises for compliance and puts something else in the public cloud. Multicloud is the answer when two public providers are named.
- "Most control" points to private cloud (for deployment models) or IaaS (for service types). Read which list the question is about.
- Azure Arc manages resources outside Azure. It doesn't move them into Azure.
- Choose reservations for a fixed VM size in one region over a long period. Choose a savings plan when the workload changes size, service or region but total spend stays steady. Choose Spot when the job can be interrupted.
- Serverless still uses servers. The difference is that you don't manage them and you pay per execution.

## Check yourself

1. A company moves a web app from its own servers to Azure App Service. Who now patches the operating system?
   <details><summary>Answer</summary>Microsoft. In PaaS the provider manages the operating system. The company still owns its data, identities and app configuration.</details>
2. A hospital must keep patient records on hardware that no other organisation uses, but wants to run its public website on Azure. Which cloud model is this?
   <details><summary>Answer</summary>Hybrid cloud. Private infrastructure for the regulated data, public cloud for the website, connected together.</details>
3. Which responsibility stays with the customer in IaaS, PaaS and SaaS alike: the physical network, the operating system or the accounts and identities?
   <details><summary>Answer</summary>Accounts and identities. The physical network is always Microsoft. The operating system moves to Microsoft in PaaS and SaaS.</details>
4. Your nightly video rendering job can restart if interrupted and you want the lowest possible compute cost. Which pricing option fits?
   <details><summary>Answer</summary>Azure Spot Virtual Machines. They use spare capacity at a deep discount, can be evicted with 30 seconds' notice and have no SLA, which is acceptable for interruptible work.</details>
5. A team runs a mix of VMs, App Service and Container Apps in several regions, and the mix changes every quarter. Overall compute spend is steady. Reservation or savings plan?
   <details><summary>Answer</summary>A savings plan for compute. It applies across eligible services and regions. Reservations are tied to a specific resource, size and region.</details>
6. A finance director asks why moving to Azure changes the type of budget line. What do you answer?
   <details><summary>Answer</summary>Cloud services are paid as you consume them, so they are operational expenditure (OpEx) rather than up-front capital expenditure (CapEx) on hardware and datacentre space.</details>
7. You need code that runs each time a file lands in Blob Storage, with no servers to manage and no cost when no files arrive. What do you use?
   <details><summary>Answer</summary>Azure Functions with a Blob Storage trigger. It is serverless, event-driven and billed on execution.</details>
8. A company runs VMware vSphere on-premises and wants to move those workloads to Azure without re-platforming them. Which service fits?
   <details><summary>Answer</summary>Azure VMware Solution. It runs VMware private clouds on dedicated Azure bare-metal hosts.</details>

## Sources

- https://learn.microsoft.com/en-us/credentials/certifications/resources/study-guides/az-900
- https://learn.microsoft.com/training/modules/describe-cloud-compute/
- https://learn.microsoft.com/training/modules/describe-cloud-compute/2-introduction-cloud-compute
- https://learn.microsoft.com/training/modules/describe-cloud-compute/3-what-cloud-compute
- https://learn.microsoft.com/training/modules/describe-cloud-compute/4-describe-shared-responsibility-model
- https://learn.microsoft.com/training/modules/describe-cloud-compute/5-define-cloud-models
- https://learn.microsoft.com/training/modules/describe-cloud-compute/6-describe-consumption-based-model
- https://learn.microsoft.com/training/modules/describe-cloud-compute/8-summary
- https://learn.microsoft.com/en-us/azure/security/fundamentals/shared-responsibility
- https://learn.microsoft.com/en-us/azure/azure-arc/overview
- https://learn.microsoft.com/en-us/azure/azure-vmware/introduction
- https://azure.microsoft.com/en-us/pricing/purchase-options/pay-as-you-go
- https://learn.microsoft.com/en-us/azure/cost-management-billing/reservations/save-compute-costs-reservations
- https://learn.microsoft.com/en-us/azure/cost-management-billing/savings-plan/savings-plan-compute-overview
- https://learn.microsoft.com/en-us/azure/cost-management-billing/savings-plan/decide-between-savings-plan-reservation
- https://learn.microsoft.com/en-us/azure/virtual-machines/spot-vms
- https://learn.microsoft.com/en-us/azure/logic-apps/logic-apps-serverless-overview
- https://learn.microsoft.com/en-us/azure/azure-functions/functions-overview
- https://learn.microsoft.com/en-us/azure/azure-functions/functions-scale
- https://learn.microsoft.com/en-us/dotnet/architecture/cloud-native/leverage-serverless-functions
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/compute
