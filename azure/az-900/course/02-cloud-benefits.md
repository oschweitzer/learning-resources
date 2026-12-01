---
tags:
  - azure
  - az-900
  - d1-cloud-concepts
status: to-review
source: microsoft-learn
---

# Benefits of cloud services

This lesson explains why organisations move to the cloud, using the words the exam uses: high availability, scalability, reliability, predictability, security, governance and manageability. The exam often gives you a short scenario and asks which benefit it illustrates, so the goal is to tell these terms apart, not only to define them.

## Exam objectives covered

- Describe the benefits of high availability and scalability in the cloud
- Describe the benefits of reliability and predictability in the cloud
- Describe the benefits of security and governance in the cloud
- Describe the benefits of manageability in the cloud

## High availability

High availability is about keeping resources up and reachable when people need them, whatever disruptions occur. When you design a solution, you take into account the availability that each service promises.

In Azure those promises are written in service-level agreements (SLAs). Each service has its own SLA, and the uptime percentage depends on how you deploy it. Azure Virtual Machines is the standard example:

| VM deployment | Monthly uptime in the SLA |
| --- | --- |
| A single VM using Premium SSD for the OS disk and all data disks | 99.9% |
| Two or more VMs in an availability set | 99.95% |
| Two or more VMs across availability zones | 99.99% |

The pattern to remember is that redundancy raises the SLA. More copies of a resource, spread across more failure domains, give a higher uptime commitment.

The current Azure reliability documentation adds some nuance that is useful even at fundamentals level:

- An SLA is a contract with conditions. If Microsoft misses the target, you receive compensation, usually service credits. Providers don't usually apply credits automatically, so you have to claim them.
- An SLA is not a guarantee that your application stays up. It covers only what the SLA defines as downtime, and it has exclusions such as planned maintenance and preview features.
- A service can have a high SLA for its core operations and a lower SLA, or none, for some features.
- Credits are typically a percentage of the monthly fee for the affected service. They don't cover lost revenue.

You may see a "composite SLA" calculated by multiplying the SLAs of several services together. The current reliability guidance warns against relying on that calculation, because it assumes services fail independently and ignores each SLA's own conditions. Use it, at most, as a rough upper bound.

## Scalability

Scalability is the ability to adjust resources to meet demand. If traffic suddenly peaks, you add resources so the system copes. If demand falls, you remove resources and stop paying for them. Because the cloud is consumption-based, scalability protects both performance and budget.

There are two directions of scaling:

| Type | What changes | Terms | Example |
| --- | --- | --- | --- |
| Vertical | The size of each resource (CPU, RAM) | Scale up, scale down | Move a VM to a size with more CPUs and memory |
| Horizontal | The number of resources | Scale out, scale in | Add more VMs or containers behind a load balancer |

Horizontal scaling can be manual or automatic. Azure Monitor autoscale adds and removes instances based on rules. A rule can be metric-based (for example, add VMs when average CPU goes above 70% and remove them when it drops to 40%) or schedule-based (for example, every Saturday at 08:00). Autoscale only scales horizontally. Vertical scaling is limited by the largest hardware available and may need a VM restart.

Supported services for autoscale include Virtual Machine Scale Sets and the Web Apps feature of Azure App Service, among others.

A shop analogy helps here. Vertical scaling is replacing your cashier with a faster one. Horizontal scaling is opening more tills when the queue grows and closing them when it shrinks.

## Reliability

Reliability is the ability of a system to recover from failures and keep working. It is also one of the five pillars of the Azure Well-Architected Framework, alongside security, cost optimisation, operational excellence and performance efficiency. The framework describes the reliability pillar in terms of resiliency, availability and recovery.

The cloud supports reliability through its decentralised design. Azure has regions around the world, so if one region suffers a major event, the others keep running. You can design applications to fail over to another region, and in some cases the platform shifts to another region for you. Later lessons cover regions, region pairs and availability zones in detail.

Reliability and availability are related but not the same. Availability is about being up right now. Reliability is about how well the system handles and recovers from failures over time.

## Predictability

Predictability means you can plan ahead with confidence. Microsoft splits it into two kinds, and both are shaped by the Well-Architected Framework.

### Performance predictability

Performance predictability is about knowing you will have the resources to give users a good experience. Cloud features that support it include:

- autoscaling, which adds resources when demand rises and removes them when it falls
- load balancing, which spreads traffic away from overloaded resources to less busy ones
- high availability, which keeps the service up during failures

### Cost predictability

Cost predictability is about forecasting cloud spend. In the cloud you can track resource usage in real time, monitor how efficiently you use resources and analyse patterns and trends to plan deployments. Before you deploy anything, the Azure pricing calculator gives you an estimate of the monthly cost of a set of Azure products.

Watch the wording. "Autoscaling and load balancing" points to performance predictability. "Forecasting spend" or "pricing calculator" points to cost predictability.

## Security and governance

### Governance

Cloud platforms include features that keep deployments within your standards, whatever service type you use:

- Templates let you deploy resources that already meet your technical and regulatory standards. When standards change, you can update resources at scale.
- Cloud-based auditing flags resources that drift from your baseline and suggests how to fix them.
- Depending on the service type, patches and updates can be applied automatically, which helps both governance and security.

Azure Policy is the main Azure example. It compares resource properties against business rules, shows compliance on a dashboard and can remediate resources in bulk. Typical uses include allowing deployments only in approved regions, enforcing consistent tags and requiring diagnostic logs. Azure Policy can deny a non-compliant change, log it or alter the resource. Policy and other governance tools are covered in depth in domain 3.

### Security

You pick the service type that matches how much security control you want:

| You want | Choose | Because |
| --- | --- | --- |
| Maximum control over security | IaaS | You manage the OS and installed software, including patches and maintenance |
| Patching and maintenance handled for you | PaaS or SaaS | The provider maintains the OS and platform |

Cloud providers are also well placed to absorb large threats like distributed denial of service (DDoS) attacks. Azure DDoS Protection is the Azure service for this. The shared responsibility documentation adds that many on-premises environments have unmet security tasks, such as delayed patching, weak physical security, limited network monitoring, outdated hardware and untested backups. Moving to the cloud shifts much of that day-to-day work to the provider, so your own team can focus on higher priorities.

Microsoft's advice is to set up good governance early, so your cloud footprint stays up to date, secure and well managed as it grows.

## Manageability

Learn splits manageability into two ideas. The names are similar, so learn them carefully.

### Management of the cloud

This is about what you can do to your cloud resources. In the cloud you can:

- scale resources automatically based on demand
- deploy resources from a preconfigured template instead of configuring them by hand
- monitor resource health and automatically replace resources that fail
- receive automatic alerts based on metrics you configure, so you see performance in real time

### Management in the cloud

This is about how you manage your environment, meaning the tools you use. You can work:

- through a web portal (the Azure portal)
- with a command-line interface (the Azure CLI)
- with APIs
- with PowerShell (Azure PowerShell)

A typical operations team combines both. It deploys from templates, checks health in the portal and scripts repeated tasks with the CLI or PowerShell. This cuts manual work and keeps configurations consistent.

## A note on sustainability

The Learn module for this lesson includes a unit on sustainability, which is not one of the exam objectives listed in the July 2026 study guide. The main idea is short. Large cloud providers can use resources more efficiently than many small on-premises setups, and you reduce waste by right-sizing, scaling down when demand falls, switching off idle resources (for example dev environments overnight and at weekends) and monitoring usage over time.

## Coming from AWS

Microsoft's "Azure for AWS professionals" pages map these AWS tools to Azure:

| AWS | Azure |
| --- | --- |
| AWS Auto Scaling | Virtual Machine Scale Sets, App Service autoscaling |
| AWS Well-Architected Tool | Azure Well-Architected Review |
| AWS Trusted Advisor | Azure Advisor |
| AWS Config | Azure Policy |
| AWS Shield | Azure DDoS Protection |
| AWS CloudFormation | Azure Resource Manager templates and Bicep |
| AWS Management Console | Azure portal |
| AWS CLI, AWS Tools for PowerShell | Azure CLI, Azure PowerShell |

Microsoft presents the Azure Well-Architected Review as the counterpart of the AWS Well-Architected Tool. It examines a workload through reliability, security, cost, operational excellence and performance efficiency, and Azure Advisor uses the same pillars to group its recommendations.

## Exam tips

- High availability is about uptime and SLAs. Scalability is about matching resources to demand. A question that mentions "99.99%" is about availability, and one that mentions "traffic spike" is about scalability.
- Scaling up or down means changing size (vertical). Scaling out or in means changing the number of instances (horizontal). The exam uses these exact verbs.
- Reliability is about recovering from failure, often by using several regions. If a scenario mentions a regional outage and the app keeps working, the benefit is reliability.
- Predictability has two flavours. Autoscaling and load balancing support performance predictability. Real-time cost tracking and the pricing calculator support cost predictability.
- "Management of the cloud" is what you do to resources (autoscale, templates, auto-replace, alerts). "Management in the cloud" is the tool you use (portal, CLI, APIs, PowerShell).
- Templates and auditing are governance. Choosing IaaS for control or PaaS/SaaS for automatic patching is security.
- An SLA is a financially backed commitment with conditions, not a promise of zero downtime.

## Check yourself

1. An online shop doubles its number of web server VMs during a sales event and halves them afterwards. Which benefit does this show, and which type of scaling?
   <details><summary>Answer</summary>Scalability, using horizontal scaling (scale out, then scale in).</details>
2. A developer moves a VM from 2 CPUs to 8 CPUs because a report runs slowly. What is this called?
   <details><summary>Answer</summary>Vertical scaling, specifically scaling up.</details>
3. Your app runs in two Azure regions. One region has an outage and users are redirected to the other without noticing. Which benefit is this?
   <details><summary>Answer</summary>Reliability, the ability to recover from failure and keep functioning, helped by the cloud's decentralised, multi-region design.</details>
4. How can you raise the SLA for a VM-based workload from 99.9% to 99.99%?
   <details><summary>Answer</summary>Run at least two VMs spread across availability zones. A single VM with Premium SSD disks has a 99.9% SLA, two or more in an availability set have 99.95%, and two or more across zones have 99.99%.</details>
5. Before migrating, a finance team wants an estimate of what a set of Azure services will cost each month. Which benefit and which tool?
   <details><summary>Answer</summary>Cost predictability, using the Azure pricing calculator.</details>
6. Your company requires that every resource has a "cost-centre" tag and lives in an EU region. Which benefit area does this belong to, and which Azure service enforces it?
   <details><summary>Answer</summary>Governance. Azure Policy can enforce allowed locations and required tags, flag non-compliant resources and remediate them.</details>
7. An operations team writes a PowerShell script to restart a group of VMs every night. Is this "management of the cloud" or "management in the cloud"?
   <details><summary>Answer</summary>Management in the cloud, because it describes the tool used (PowerShell). Automatic replacement of failing resources would be management of the cloud.</details>
8. A security lead wants full control over OS hardening and patch timing. Which service type gives the most control?
   <details><summary>Answer</summary>IaaS. You manage the operating system and installed software. PaaS and SaaS hand patching to the provider.</details>

## Sources

- https://learn.microsoft.com/en-us/credentials/certifications/resources/study-guides/az-900
- https://learn.microsoft.com/training/modules/describe-benefits-use-cloud-services/
- https://learn.microsoft.com/training/modules/describe-benefits-use-cloud-services/1-introduction
- https://learn.microsoft.com/training/modules/describe-benefits-use-cloud-services/2-high-availability-scalability-cloud
- https://learn.microsoft.com/training/modules/describe-benefits-use-cloud-services/3-reliability-predictability-cloud
- https://learn.microsoft.com/training/modules/describe-benefits-use-cloud-services/4-security-governance-cloud
- https://learn.microsoft.com/training/modules/describe-benefits-use-cloud-services/5-manageability-cloud
- https://learn.microsoft.com/training/modules/describe-benefits-use-cloud-services/5a-describe-sustainability-cloud
- https://learn.microsoft.com/training/modules/describe-benefits-use-cloud-services/7-summary
- https://learn.microsoft.com/en-us/azure/reliability/concept-service-level-agreements
- https://learn.microsoft.com/en-us/azure/sap/workloads/sap-hana-availability-overview
- https://learn.microsoft.com/en-us/azure/azure-monitor/autoscale/autoscale-overview
- https://learn.microsoft.com/en-us/azure/well-architected/pillars
- https://learn.microsoft.com/en-us/azure/governance/policy/overview
- https://learn.microsoft.com/en-us/azure/security/fundamentals/shared-responsibility
- https://azure.microsoft.com/en-us/pricing/purchase-options/pay-as-you-go
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/compute
