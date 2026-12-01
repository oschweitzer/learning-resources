---
tags:
  - azure
  - az-900
  - d1-cloud-concepts
status: to-review
source: microsoft-learn
---

# Cloud service types

This lesson covers the three cloud service types: infrastructure as a service (IaaS), platform as a service (PaaS) and software as a service (SaaS). Each one draws the shared responsibility line in a different place, which decides how much control and how much work you keep. Expect scenario questions that describe a need and ask which service type fits.

## Exam objectives covered

- Describe infrastructure as a service (IaaS)
- Describe platform as a service (PaaS)
- Describe software as a service (SaaS)
- Identify appropriate use cases for each cloud service type (IaaS, PaaS, and SaaS)

## The big picture

The three types are layers of the same stack. Going from IaaS to PaaS to SaaS, the provider takes over more layers and you give up flexibility in exchange for less operational work.

A transport analogy works well. IaaS is leasing a car. You choose where to drive, but you fuel it, service it and insure it. PaaS is a taxi. You pick the destination and the driver handles the vehicle. SaaS is a bus ticket. The route, timetable and vehicle are all fixed, and you just get on.

| Layer | IaaS | PaaS | SaaS |
| --- | --- | --- | --- |
| Data, identities, access | You | You | You |
| Applications | You | Shared | Shared |
| Network controls | You | Shared | Microsoft |
| Operating system | You | Microsoft | Microsoft |
| Physical hosts, network, datacentre | Microsoft | Microsoft | Microsoft |

This table is a simplified view of the Azure shared responsibility matrix covered in [lesson 1](01-cloud-computing.md). Note the top row. Whatever the service type, your data, your identities and who has access remain your job.

## Infrastructure as a service (IaaS)

IaaS is the most flexible service type and gives you the most control. Microsoft looks after the physical hardware, the physical network, connectivity to the internet and physical security. You handle everything above that, including:

- installing, configuring and maintaining the operating system, including patching
- network configuration, such as firewalls and network segmentation
- database and storage configuration
- the applications and their security controls

In effect, you rent hardware in a cloud datacentre and decide what to do with it. You get maximum flexibility and the largest share of operational work.

Azure examples given in Microsoft's shared responsibility documentation are Azure Virtual Machines, Azure Disk Storage and virtual networks.

### When IaaS fits

- Lift-and-shift migration. You build cloud resources that look like your on-premises datacentre and then move your workloads onto that infrastructure.
- Testing and development. You can copy established configurations into new environments quickly and start or stop them whenever you need, while keeping full control.
- Any case where you need full control of the OS, for example specific OS settings, custom software that has to be installed on the machine, or your own patch schedule.

A related example is Azure VMware Solution. Microsoft runs the VMware hosts and platform software, while you still install and patch the guest operating systems and applications inside your VMs, which is an IaaS-style split.

## Platform as a service (PaaS)

PaaS sits between renting datacentre space (IaaS) and buying a finished product (SaaS). Microsoft maintains the physical infrastructure, physical security and internet connection, and also the operating systems, middleware, development tools and managed runtimes. You don't deal with licensing or patching for the operating system or the database engine.

You focus on your application code, your data and your access controls. Some networking and application security settings are shared, depending on how the service is configured. For example, Microsoft provides baseline network security and you configure the application-level network controls.

Azure examples given in Microsoft's documentation are Azure App Service, Azure Functions, Azure SQL Database and Azure Storage. The difference from IaaS shows clearly with databases. With Azure SQL Database, Microsoft maintains the database engine and you look after the data. With SQL Server installed on your own Azure VM (IaaS), you patch and update the database software as well.

### When PaaS fits

- Development framework. Developers build or customise cloud applications on top of ready-made components. Scalability, high availability and multitenancy come with the platform, so there is less code to write.
- Analytics or business intelligence. Teams use tools provided as a service to analyse and mine data, find patterns and predict outcomes to improve planning and decisions.
- Any case where the team wants to ship code without managing VMs, OS updates or runtime installs.

Serverless services such as Azure Functions and Azure Logic Apps are an even more managed form of this. Microsoft's docs list Azure Functions under PaaS in the shared responsibility model.

## Software as a service (SaaS)

SaaS is the most complete service type from a product point of view. You rent or use a finished application. Email, financial software, messaging apps and connectivity software are typical examples. Microsoft names Microsoft 365 and Dynamics 365 as SaaS examples.

SaaS is the least flexible type, because you work with the application as the provider built it. It is also the easiest to start with and needs the least technical knowledge. Microsoft manages almost the whole stack, including infrastructure, platform and application maintenance. You mainly manage:

- your data
- identity and access settings (who can sign in and what they can do)
- the security of the devices that connect, although the current docs mark client devices as shared in SaaS because Microsoft can provide some device management features

Microsoft's own example is a team using a SaaS collaboration platform. The team handles user onboarding, access controls and data governance, while the provider handles infrastructure patching, application updates and availability.

### When SaaS fits

- Email and messaging
- Productivity applications
- Finance and expense tracking

In general, SaaS fits when an off-the-shelf application already meets the need and you don't want to build or run anything yourself.

## Choosing a service type

| If the scenario says... | Choose |
| --- | --- |
| Move existing servers to the cloud quickly without changing the apps | IaaS |
| Need full control of the operating system or custom software on the machine | IaaS |
| Spin up and tear down test environments that copy production configurations | IaaS |
| Developers want to deploy code without managing servers or OS patches | PaaS |
| Build an app with built-in scaling and high availability | PaaS |
| Analyse company data with managed analytics tools | PaaS |
| Give staff email, calendars and document editing | SaaS |
| Use a ready-made finance or CRM application with minimal IT effort | SaaS |

A quick rule for the exam is to ask what the customer manages. If they manage the OS, it is IaaS. If they manage only the code and data, it is PaaS. If they manage only users and data in a finished product, it is SaaS.

Real solutions often mix types. A company might run a legacy app on Azure VMs, host a new API on App Service and use Microsoft 365 for email, all at the same time. Microsoft's documentation notes that many Azure solutions combine service models.

## Coming from AWS

Microsoft's "Azure for AWS professionals" pages map the typical examples of each service type:

| Service type | AWS | Azure |
| --- | --- | --- |
| IaaS | Amazon EC2 instance types | Azure Virtual Machines |
| IaaS | Amazon EBS | Azure managed disks |
| PaaS | AWS Elastic Beanstalk | Azure App Service |
| PaaS (serverless) | AWS Lambda | Azure Functions |
| SaaS | Amazon WorkMail, Amazon Chime | Microsoft 365 |
| SaaS (buying third-party apps) | AWS Marketplace | Microsoft Marketplace |

Microsoft notes that the services don't always map one-to-one, and some exist on only one platform.

## Exam tips

- IaaS gives the most control and the most responsibility. SaaS gives the least of both. PaaS is in the middle.
- "Lift and shift" in a question almost always points to IaaS.
- "Developers", "deploy code" and "no need to manage the OS" point to PaaS.
- "Email", "productivity suite", "Microsoft 365" or "ready to use" point to SaaS.
- In every service type, the customer is responsible for data, identities and access. A question that asks who is responsible for your data in SaaS is still answered "the customer".
- Azure SQL Database is PaaS. SQL Server installed on an Azure VM is IaaS. Expect a question that tests this difference.
- The physical datacentre, network and hosts are always Microsoft's responsibility, even in IaaS.

## Check yourself

1. A company must move 40 on-premises servers to Azure within a month and has no time to change the applications. Which service type fits?
   <details><summary>Answer</summary>IaaS. Lift-and-shift migration onto Azure Virtual Machines keeps the existing configuration and needs no code changes.</details>
2. A development team wants to publish a web API without patching servers or installing runtimes. Which service type and which Azure service?
   <details><summary>Answer</summary>PaaS, for example Azure App Service. Microsoft manages the OS and runtime, and the team manages its code and data.</details>
3. A small business wants email, calendars and document editing for 20 staff with no IT team. Which service type?
   <details><summary>Answer</summary>SaaS, for example Microsoft 365. The provider runs the application and the business manages users and data.</details>
4. In a SaaS deployment, who is responsible for the accuracy and protection of the data stored in the app?
   <details><summary>Answer</summary>The customer. Data, identities and access stay with the customer in every service type.</details>
5. A database team runs SQL Server on an Azure VM. A colleague says Microsoft will patch the database engine. Is that right?
   <details><summary>Answer</summary>No. SQL Server on a VM is IaaS, so the customer patches the OS and the database software. With Azure SQL Database (PaaS), Microsoft maintains the engine.</details>
6. Which service type gives the most control over the operating system, and what is the trade-off?
   <details><summary>Answer</summary>IaaS. The trade-off is the largest operational responsibility, including OS installation, configuration and patching.</details>
7. A data team wants to analyse sales data and predict trends using tools provided as a managed service, without building infrastructure. Which service type does Learn associate with this?
   <details><summary>Answer</summary>PaaS. Learn lists analytics and business intelligence as a typical PaaS scenario.</details>
8. In PaaS, network controls are shared. What does each side typically handle?
   <details><summary>Answer</summary>Microsoft provides baseline network security for the platform. The customer configures application-level network controls.</details>

## Sources

- https://learn.microsoft.com/en-us/credentials/certifications/resources/study-guides/az-900
- https://learn.microsoft.com/training/modules/describe-cloud-service-types/
- https://learn.microsoft.com/training/modules/describe-cloud-service-types/1-introduction
- https://learn.microsoft.com/training/modules/describe-cloud-service-types/2-describe-infrastructure-service
- https://learn.microsoft.com/training/modules/describe-cloud-service-types/3-describe-platform-service
- https://learn.microsoft.com/training/modules/describe-cloud-service-types/4-describe-software-service
- https://learn.microsoft.com/training/modules/describe-cloud-service-types/6-summary
- https://learn.microsoft.com/training/modules/describe-cloud-compute/4-describe-shared-responsibility-model
- https://learn.microsoft.com/en-us/azure/security/fundamentals/shared-responsibility
- https://learn.microsoft.com/en-us/azure/azure-vmware/introduction
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/compute
