---
tags:
  - azure
  - fundamentals
status: to-review
source: microsoft-learn
---

# Azure core services, seen from AWS

Written for someone who already knows AWS. Each section says what the Azure service does and where it behaves differently from its AWS cousin. The full one-to-one mapping lives in [[aws-to-azure]].

Checked against Microsoft Learn in November 2026. Azure renames services often, so check the date before trusting a name.

## How Azure is organised

This is the part that confuses AWS people most, so it comes first.

```text
Microsoft Entra tenant          (identity directory, one per organisation)
└── Root management group
    └── Management groups       (≈ AWS Organizations OUs, up to 6 levels)
        └── Subscriptions       (≈ AWS account: billing, quotas, isolation boundary)
            └── Resource groups (no real AWS equivalent, mandatory)
                └── Resources   (VM, storage account, database...)
```

- A tenant is created with your first Azure account. It is a Microsoft Entra ID directory (formerly Azure Active Directory) holding users, groups and app registrations. Unlike AWS there is no dedicated management account: administration sits at the tenant level.
- A subscription is the closest thing to an AWS account. It is the billing unit and the boundary for quotas and limits.
- Every resource must live in exactly one resource group. A resource group is a lifecycle and permission container (delete the group and everything inside goes with it). Resources in a group can sit in different regions. Think of it as a mandatory, first-class version of AWS Resource Groups plus a CloudFormation stack's "delete everything" behaviour.
- Azure Resource Manager (ARM) is the single control plane. The portal, CLI, PowerShell, SDKs, Bicep and Terraform all go through it.
- Permissions and policies set at a scope (management group, subscription, resource group, resource) are inherited by everything below.

## Regions and availability zones

- A region works as on AWS. An availability zone is one or more physically separate datacentres with independent power, cooling and networking. Not every Azure region has zones.
- Zone numbers are logical and mapped per subscription. Zone 1 in one subscription may be a different physical zone from zone 1 in another (the same idea as AWS AZ names vs AZ IDs).
- Services come in three flavours. Zone-redundant services spread themselves across zones and Microsoft handles failover. Zonal services are pinned to one zone you choose, and you handle failover. Nonzonal (regional) services can land in any zone, so a zone outage can take them down.
- Region pairs have no AWS equivalent. Some regions are paired with another region in the same geography, used by a few services for geo-replication (GRS storage, for example) and for staggered platform updates. A pair is not a disaster recovery plan by itself, and many recent regions have no pair.
- Edge options: Azure Extended Zones (≈ Local Zones), Azure Local (formerly Azure Stack HCI, ≈ Outposts), Azure Arc to manage on-premises or other-cloud servers and Kubernetes from Azure.

## Identity and access

| Concept | What it does |
| --- | --- |
| Microsoft Entra ID | The identity provider: users, groups, MFA, conditional access, SSO. Covers what IAM users and IAM Identity Center do on AWS. |
| Azure RBAC | Authorisation on Azure resources. You assign a role (Owner, Contributor, Reader or one of hundreds of built-in roles) to a principal at a scope. There are no JSON policy documents attached to users like on AWS. |
| Managed identity | An identity Azure gives to a resource (VM, Function, App Service...) so the code can call other services without secrets. It plays the role of an IAM role attached to an EC2 instance or a Lambda. System-assigned identities die with the resource, user-assigned ones are standalone and reusable. |
| Azure Policy | Rules that audit, deny or auto-fix resource configurations (allowed regions, mandatory tags, no public IPs...). Sits between SCPs and AWS Config. |
| Entra External ID | Customer-facing identity (sign-up, social login). The Cognito equivalent. |
| Key Vault | Secrets, keys and certificates in one service (≈ Secrets Manager + KMS + part of ACM). Managed HSM is the single-tenant HSM option (≈ CloudHSM). |

Two traps for AWS people. Entra ID roles (directory admin, user admin) and Azure RBAC roles (rights on resources) are two separate systems. And there is no "deny by default unless a policy allows" document to write: you grant roles, and Azure Policy restricts what can be deployed.

## Compute

| Service | Notes |
| --- | --- |
| Virtual Machines | Same idea as EC2. Sizes are named by family and version, like `D4s_v5`. Billing is per second. Disks are managed disks (≈ EBS). Sizes with a `d` in the name have a local temporary disk (≈ instance store). |
| Virtual Machine Scale Sets | Groups of identical VMs with autoscaling (≈ Auto Scaling groups). Flexible orchestration mode spreads VMs across fault domains and zones. |
| App Service | PaaS for web apps and APIs (.NET, Java, Node.js, Python, PHP) or a Linux container. You pay for an App Service plan (the underlying VMs) and can run several apps on it. Deployment slots give staging/production swaps out of the box. Closest to Elastic Beanstalk, with App Runner-style container hosting too. |
| Azure Functions | Serverless functions (≈ Lambda). The Flex Consumption plan is the recommended serverless plan: Linux only, scale to zero, VNet integration, optional always-ready instances against cold starts. Premium and Dedicated plans run on reserved instances. The old Consumption plan is legacy (Windows only now). |
| Durable Functions | Stateful workflows written as code inside Functions. One of the two Step Functions equivalents, Logic Apps being the other. |
| Container Apps | Serverless containers built on Kubernetes, KEDA and Dapr, without managing the cluster. Scales to zero. Covers most ECS on Fargate and App Runner use cases. |
| Container Instances (ACI) | Run a single container or a group on demand, no orchestration. Also used as virtual nodes for AKS. |
| Azure Kubernetes Service (AKS) | Managed Kubernetes (≈ EKS). AKS Automatic is the opinionated mode with production defaults, AKS Standard gives full control. |
| Container Registry (ACR) | Image registry (≈ ECR). |
| Static Web Apps | Static front ends with Git-based CI/CD and optional serverless APIs (≈ Amplify Hosting). |
| Azure Batch | Large parallel and HPC jobs (≈ AWS Batch). |

Purchasing options map well: pay-as-you-go (On-Demand), Reservations for one or three years (Reserved Instances), Azure savings plan for compute (Savings Plans), Spot VMs (Spot Instances). Azure Hybrid Benefit lets you reuse existing Windows Server and SQL Server licences, which can cut costs a lot for Microsoft-heavy shops.

## Storage

Most storage hangs off a storage account. The account has a globally unique name (like an S3 bucket name) and holds four services:

| Service inside the account | AWS cousin | Notes |
| --- | --- | --- |
| Blob Storage | S3 | Objects live in containers, and a container is roughly an S3 bucket. URL: `https://<account>.blob.core.windows.net/<container>/<blob>`. |
| Azure Files | EFS, FSx for Windows | Managed SMB and NFS shares. Azure File Sync caches shares on Windows servers on-premises. |
| Queue Storage | SQS (basic) | Simple, high-volume work queues. |
| Table Storage | DynamoDB (basic) | Cheap key-attribute store with limited features. |

Data Lake Storage is Blob Storage with the hierarchical namespace switched on, used for analytics (the S3 data lake equivalent).

Redundancy is chosen per account:

| Option | Copies | Rough AWS comparison |
| --- | --- | --- |
| LRS | 3 copies in one datacentre | S3 One Zone-IA level of protection |
| ZRS | 3 copies across 3 zones | S3 Standard |
| GRS | LRS + asynchronous copy to the paired region | S3 Standard + Cross-Region Replication, without you configuring it |
| GZRS | ZRS + asynchronous copy to the paired region | Same, with zone redundancy in the primary |

RA-GRS and RA-GZRS add read access to the secondary region. Without the RA- prefix, the secondary is only readable after a failover.

Blob access tiers:

| Tier | Minimum retention | AWS equivalent |
| --- | --- | --- |
| Hot | none | S3 Standard |
| Cool | 30 days | S3 Standard-IA |
| Cold | 90 days | S3 Glacier Instant Retrieval |
| Archive | 180 days, offline, rehydration takes hours | S3 Glacier Flexible Retrieval and Deep Archive |

Lifecycle management policies move blobs between tiers, like S3 lifecycle rules. Shared access signatures (SAS) are the equivalent of S3 presigned URLs.

Disks: managed disks come as Standard HDD, Standard SSD, Premium SSD, Premium SSD v2 (IOPS and throughput set independently of size, like gp3) and Ultra Disk (≈ io2 Block Express). Managed disks are not part of a storage account.

## Databases

| Service | Notes |
| --- | --- |
| Azure SQL Database | Managed SQL Server engine as PaaS. Serverless tier with auto-pause. Hyperscale tier for very large databases. |
| Azure SQL Managed Instance | Near full SQL Server compatibility (SQL Agent, cross-database queries) for lift and shift. Closer to RDS for SQL Server than SQL Database is. |
| Azure Database for PostgreSQL / for MySQL | Managed open-source engines (flexible server), the RDS equivalent. |
| Azure HorizonDB (preview) | Cloud-native PostgreSQL with compute and storage split, aimed at the Aurora PostgreSQL space. Still in preview. |
| Azure Cosmos DB | Globally distributed multi-model NoSQL. You pick an API per account: NoSQL (native), MongoDB, Cassandra, Gremlin (graph), Table. Capacity is in request units per second (RU/s), provisioned, autoscale or serverless. Five consistency levels: strong, bounded staleness, session (default), consistent prefix, eventual. Main DynamoDB equivalent, but the data model, indexing (everything indexed by default) and pricing differ. |
| Azure DocumentDB | MongoDB-compatible, vCore-based (≈ Amazon DocumentDB). |
| Azure Managed Redis | Managed Redis Enterprise for caching and sessions (≈ ElastiCache). Not a durable primary store, so there is no MemoryDB equivalent. |

## Networking

| Service | Notes |
| --- | --- |
| Virtual Network (VNet) | Same role as a VPC. Big difference: a subnet is regional and spans all zones, while an AWS subnet sits in one AZ. |
| Network security group (NSG) | Stateful allow/deny rules with priorities, attached to a subnet, a NIC or both. It covers what security groups do and part of what NACLs do. There is no stateless NACL equivalent. Application security groups let NSG rules target groups of VMs by role rather than by IP. |
| Outbound internet | No internet gateway concept. VNets created with API versions released after 31 March 2026 get private subnets by default, so VMs need an explicit outbound path: NAT Gateway, a public IP on the VM, or load balancer outbound rules. |
| NAT Gateway | Outbound-only internet for a subnet. Can hold several public IPs. |
| Load Balancer | Layer 4, TCP/UDP (≈ NLB). A cross-region (global) tier exists with a single anycast IP (≈ Global Accelerator at layer 4). |
| Application Gateway | Regional layer 7 load balancer with optional WAF (≈ ALB + AWS WAF). |
| Azure Front Door | Global entry point that combines CDN, layer 7 routing and WAF (≈ CloudFront + part of Global Accelerator). |
| Traffic Manager | DNS-based routing and failover (≈ Route 53 routing policies). |
| Azure DNS | Public and private DNS zones (≈ Route 53 hosted zones). On Azure, routing and hosting zones are two separate services. |
| Private Endpoint / Private Link | Private IP in your VNet for a PaaS service or a customer service (≈ interface VPC endpoints and PrivateLink). Service endpoints are an older, lighter option that keeps the service's public IP but routes over the Azure backbone. |
| VNet peering | Same as VPC peering, not transitive. Hub-and-spoke uses a hub VNet with a firewall or Azure Virtual WAN (≈ Transit Gateway). |
| VPN Gateway | Site-to-site and point-to-site VPN (≈ Site-to-Site VPN + Client VPN). |
| ExpressRoute | Dedicated private link to Azure (≈ Direct Connect). Global Reach links on-premises sites through Microsoft's backbone. |
| Azure Firewall | Managed stateful firewall, Basic / Standard / Premium tiers (≈ Network Firewall). |
| Azure Bastion | RDP/SSH to VMs from the portal without public IPs (≈ Session Manager / EC2 Instance Connect Endpoint). |
| DDoS Protection | Basic protection is always on. Network Protection and IP Protection are the paid tiers (≈ Shield Standard / Advanced). |
| Network Watcher | Flow logs, connection troubleshooting, topology (≈ VPC Flow Logs + Reachability Analyzer). |

## Messaging and integration

| Service | Use it for |
| --- | --- |
| Service Bus | Enterprise broker: queues and topics with subscriptions, FIFO through sessions, transactions, duplicate detection, dead-lettering, JMS support. Covers SQS FIFO, SNS-to-SQS fan-out and Amazon MQ cases. |
| Queue Storage | Basic, cheap, high-volume queues (≈ SQS standard). |
| Event Grid | Push-based routing of discrete events from Azure services or your apps to handlers (≈ EventBridge). |
| Event Hubs | Partitioned high-throughput event streaming with replay. Exposes a Kafka-compatible endpoint (≈ Kinesis Data Streams, and an alternative to MSK, though it is not a real Kafka cluster). |
| Logic Apps | Low-code workflows with hundreds of connectors (≈ Step Functions + AppFlow). |
| API Management | API gateway, developer portal, policies, also used as an AI gateway (≈ API Gateway). |

## Monitoring, governance and security

| Service | Notes |
| --- | --- |
| Azure Monitor | Umbrella for metrics, logs and alerts (≈ CloudWatch). Logs go to a Log Analytics workspace and are queried with KQL (Kusto Query Language). |
| Application Insights | APM part of Azure Monitor, based on OpenTelemetry (≈ X-Ray + CloudWatch Application Signals). |
| Activity log | Who did what on resources at the control-plane level (≈ CloudTrail management events). |
| Azure Advisor | Cost, security, reliability and performance recommendations (≈ Trusted Advisor + Compute Optimizer). |
| Cost Management | Cost analysis, budgets, exports (≈ Cost Explorer, Budgets, CUR). |
| Microsoft Defender for Cloud | Security posture management and workload threat protection (≈ Security Hub + Inspector + part of GuardDuty). |
| Microsoft Sentinel | Cloud SIEM and SOAR. Microsoft maps it to GuardDuty, although it covers more ground. |
| Azure Backup / Site Recovery | Backup of VMs, disks, databases and files (≈ AWS Backup). Site Recovery replicates VMs to another region (≈ Elastic Disaster Recovery). |
| Microsoft Purview | Data catalogue, classification, lineage and governance (≈ Glue Data Catalog + Lake Formation + Macie). |

## Infrastructure as code and tooling

- ARM templates are the native JSON format (≈ raw CloudFormation JSON).
- Bicep is the recommended DSL. It compiles to ARM and is much more readable. Deployment stacks add CloudFormation-like lifecycle management (deleting resources removed from the template).
- Terraform has first-class support with the `azurerm` and `azapi` providers.
- Azure Developer CLI (`azd`) scaffolds and deploys whole apps from templates (≈ Copilot / SAM CLI spirit).
- Azure CLI (`az`), Azure PowerShell and Cloud Shell cover what the AWS CLI and CloudShell do.
- Azure DevOps and GitHub Actions handle CI/CD (≈ CodePipeline + CodeBuild + CodeDeploy).

## Data and AI

| Service | Notes |
| --- | --- |
| Microsoft Foundry (formerly Azure AI Foundry) | Platform for generative AI: model catalogue (OpenAI, Anthropic, Meta, Mistral...), agents, evaluation (≈ Bedrock). Speech, Translator, Language and Document Intelligence are now grouped as Foundry Tools (≈ Polly, Transcribe, Translate, Comprehend, Textract). |
| Azure Machine Learning | Train, deploy and run MLOps (≈ SageMaker). |
| Azure AI Search | Full-text, vector and hybrid search with semantic ranking, often used for RAG (≈ OpenSearch Service for app search, Kendra). |
| Microsoft Fabric | Integrated SaaS analytics over OneLake: Data Factory, Spark data engineering, data warehouse, real-time intelligence, Power BI. No single AWS equivalent, it bundles what Glue, EMR, Redshift, Athena and QuickSight do separately. |
| Azure Data Factory | Standalone data integration and ETL pipelines (≈ Glue). |
| Azure Databricks | First-party managed Databricks (≈ EMR, or Databricks on AWS). |
| Azure Data Explorer | Fast log and time-series analytics in KQL (≈ OpenSearch for logs, Timestream). |
| Power BI | BI and dashboards (≈ QuickSight). |

## Traps for AWS people

- Resource groups are mandatory, and deleting one deletes everything inside.
- Subnets span zones. You do not create one subnet per AZ.
- No NACLs. NSGs are stateful and can sit on the subnet and on the NIC at the same time, and both must allow the traffic.
- Route 53 is split into Azure DNS (zones) and Traffic Manager (routing). ELB is split into Load Balancer (L4) and Application Gateway (L7).
- SQS maps to two services: Queue Storage for simple queues, Service Bus as soon as you need FIFO, topics or transactions.
- Storage redundancy (LRS/ZRS/GRS/GZRS) is a setting on the storage account, not on each object.
- The name of a storage account, an App Service app or a Key Vault is part of a public DNS name, so it must be globally unique.
- Azure renames services often: Azure AD became Entra ID, Azure AI Foundry became Microsoft Foundry, Azure Stack HCI became Azure Local, Cosmos DB for MongoDB vCore became Azure DocumentDB. Old names still fill blog posts and Stack Overflow answers.

## See also

[[aws-to-azure]], [[global-infrastructure]], [[iam]], [[vpc]]

## Sources

- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/accounts
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/regions-zones
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/compute
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/storage
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/databases
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/networking
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/messaging
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/data-ai
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/analytics
- https://learn.microsoft.com/en-us/azure/azure-functions/functions-scale
- https://learn.microsoft.com/en-us/azure/virtual-network/ip-services/default-outbound-access
- https://learn.microsoft.com/en-us/azure/storage/common/storage-redundancy
