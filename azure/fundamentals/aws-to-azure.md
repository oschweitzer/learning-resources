---
tags:
  - azure
  - aws
  - fundamentals
  - comparison
status: to-review
source: microsoft-learn
---

# AWS to Azure service mapping

One table per domain. The third column says where the match is loose, because "equivalent" rarely means feature for feature. Details on each Azure service are in [[core-services]].

Based on Microsoft's "Azure for AWS professionals" pages, checked in November 2026.

## Organisation and identity

| AWS | Azure | Differences worth knowing |
| --- | --- | --- |
| AWS account | Subscription | Both are the billing and quota boundary. |
| AWS Organizations (root, OUs) | Microsoft Entra tenant + management groups | No dedicated management account on Azure, admin happens at tenant level. |
| Resource Groups / Tag Editor | Resource groups + tags | On Azure every resource must belong to exactly one resource group. |
| Service control policies (SCP) | Azure Policy + RBAC at management group scope | Azure Policy restricts what can be deployed, RBAC what principals can do. |
| Control Tower | Azure landing zones (+ Lighthouse for cross-tenant management) | Landing zones are a reference architecture deployed with IaC, not a single managed service. |
| IAM users, groups, Identity Center | Microsoft Entra ID | Single directory for workforce identity and SSO. |
| IAM policies and roles on resources | Azure RBAC | Role assignments at a scope, no JSON policy attached to users. |
| IAM role for EC2 / Lambda | Managed identity | System-assigned or user-assigned. |
| Cognito | Entra External ID | |
| Directory Service | Entra Domain Services | |
| KMS | Key Vault (keys) | |
| CloudHSM | Key Vault Managed HSM | |
| Secrets Manager | Key Vault (secrets) | |
| SSM Parameter Store, AppConfig | Azure App Configuration | Often paired with Key Vault references. |
| Certificate Manager (ACM) | Key Vault certificates, plus managed certificates in App Service and Front Door | |

## Compute

| AWS | Azure | Differences worth knowing |
| --- | --- | --- |
| EC2 | Virtual Machines | Sizes named like `D4s_v5`. Per-second billing on both. |
| EC2 Auto Scaling | Virtual Machine Scale Sets | App Service and Container Apps have their own autoscaling. |
| On-Demand / Reserved / Savings Plans / Spot | Pay-as-you-go / Reservations / Azure savings plan for compute / Spot VMs | Azure Hybrid Benefit (reuse Windows Server and SQL Server licences) has no direct AWS match. |
| Spread placement group | Scale set fault domains | |
| Cluster placement group | Proximity placement group | |
| Lambda | Azure Functions | Flex Consumption is the recommended serverless plan. |
| Step Functions | Durable Functions (code) or Logic Apps (low-code) | |
| Elastic Beanstalk | App Service | App Service has deployment slots for staging swaps. |
| App Runner | App Service (Linux container) or Container Apps | |
| Amplify Hosting | Static Web Apps | |
| Lightsail | No dedicated service | App Service or B-series VMs. |
| ECS | Container Apps | Container Apps hides the orchestrator (built on Kubernetes, KEDA, Dapr). |
| Fargate | Container Apps or Container Instances | ACI for single on-demand containers or AKS virtual nodes. |
| EKS | AKS | AKS Automatic (opinionated) or AKS Standard (full control). |
| ECR | Container Registry (ACR) | |
| ECS / EKS Anywhere | Azure Arc-enabled Kubernetes, AKS on Azure Arc | |
| AWS Batch | Azure Batch | |
| ParallelCluster | Azure CycleCloud | |
| Outposts | Azure Local | |
| Local Zones / Wavelength | Azure Extended Zones / multi-access edge compute | |

## Storage

| AWS | Azure | Differences worth knowing |
| --- | --- | --- |
| S3 | Blob Storage (in a storage account) | Container ≈ bucket. Storage account name is globally unique. |
| S3 presigned URL | Shared access signature (SAS) | |
| S3 Standard / Standard-IA | Hot / Cool tier (30-day minimum) | |
| S3 Glacier Instant Retrieval | Cold tier (90-day minimum) | |
| S3 Glacier Flexible Retrieval, Deep Archive | Archive tier (180-day minimum, offline) | Must rehydrate before reading, takes hours. |
| S3 Cross-Region Replication | GRS / GZRS redundancy, or object replication | GRS copies to the paired region asynchronously without extra setup. |
| S3 as data lake | Data Lake Storage (Blob + hierarchical namespace), or OneLake in Fabric | |
| EBS gp3 | Premium SSD v2 (or Standard / Premium SSD) | |
| EBS io2 Block Express | Ultra Disk | |
| EC2 instance store | Local temp disk (VM sizes with a `d`) | |
| EFS | Azure Files (NFS) | |
| FSx for Windows File Server | Azure Files (SMB) | |
| FSx for Lustre | Azure Managed Lustre | |
| FSx for NetApp ONTAP | Azure NetApp Files | |
| Storage Gateway (File) | Azure File Sync, Data Box Gateway | Tape Gateway and Volume Gateway have no Azure equivalent. |
| DataSync | Azure Storage Mover, Azure File Sync | |
| Snow Family | Data Box | |
| AWS Backup | Azure Backup | |

## Databases

| AWS | Azure | Differences worth knowing |
| --- | --- | --- |
| RDS for SQL Server | Azure SQL Database, Azure SQL Managed Instance | Managed Instance for near-full SQL Server compatibility. |
| RDS for PostgreSQL / MySQL | Azure Database for PostgreSQL / for MySQL (flexible server) | |
| Aurora Serverless | Azure SQL Database serverless | Different engine and billing model. |
| Aurora PostgreSQL | Azure HorizonDB | Preview, check status before production use. |
| RDS for Oracle | Oracle on Azure VMs, or Oracle Database@Azure | |
| DynamoDB | Cosmos DB for NoSQL | Different consistency (5 levels), indexing (all by default) and RU/s pricing. Not a drop-in replacement. |
| DynamoDB (simple key-value) | Table Storage | |
| DocumentDB | Azure DocumentDB, or Cosmos DB for MongoDB (RU-based) | |
| Keyspaces | Cosmos DB for Apache Cassandra, Managed Instance for Apache Cassandra | |
| Neptune | Cosmos DB for Apache Gremlin | Property graph only, no RDF/SPARQL. |
| ElastiCache | Azure Managed Redis | |
| MemoryDB | No equivalent | Azure Managed Redis is a cache, not a durable primary store. |
| Timestream | Azure Data Explorer, Fabric Eventhouse | |
| DMS | Azure Database Migration Service | |

## Networking and content delivery

| AWS | Azure | Differences worth knowing |
| --- | --- | --- |
| VPC | Virtual Network (VNet) | Subnets are regional and span all zones. |
| Security group | Network security group (NSG), application security groups | NSG is stateful, has allow and deny rules with priorities, and attaches to a subnet or a NIC. |
| Network ACL | No direct equivalent | NSG on the subnet covers most cases. |
| Internet gateway | No object to create | New VNets have private subnets by default, outbound needs NAT Gateway, a public IP or LB outbound rules. |
| NAT gateway | NAT Gateway | Azure's can hold several public IPs. |
| Route tables | User-defined routes (UDR) | |
| VPC peering | VNet peering | Not transitive on either side. |
| Transit Gateway | Azure Virtual WAN, or a hub VNet with Azure Firewall | |
| Interface endpoint / PrivateLink | Private Endpoint / Private Link | |
| Gateway endpoint (S3, DynamoDB) | Service endpoints (loose match) | Service endpoints keep the service's public IP but route over the Azure backbone. |
| Site-to-Site VPN, Client VPN | VPN Gateway | |
| Direct Connect | ExpressRoute | |
| Direct Connect gateway | ExpressRoute Global Reach | |
| NLB | Load Balancer | |
| ALB | Application Gateway | WAF is an option on Application Gateway. |
| Gateway Load Balancer | Gateway Load Balancer | Same name, same idea (insert third-party appliances). |
| Route 53 (hosted zones) | Azure DNS | |
| Route 53 routing policies | Traffic Manager | DNS-based routing and failover. |
| CloudFront | Azure Front Door | Front Door also does global L7 routing and WAF. |
| Global Accelerator | Front Door (L7) or cross-region Load Balancer (L4, anycast IP) | |
| VPC Lattice | No single equivalent | Mix of Private Link, Application Gateway for Containers and API Management. |
| Cloud Map | Built-in discovery in AKS, Container Apps | |
| VPC Flow Logs | Virtual network flow logs (Network Watcher) | |
| Network Firewall | Azure Firewall | |
| WAF | Azure Web Application Firewall (on Application Gateway or Front Door) | |
| Shield Standard / Advanced | DDoS infrastructure protection / DDoS Network or IP Protection | |
| Session Manager, EC2 Instance Connect Endpoint | Azure Bastion | |

## Messaging and integration

| AWS | Azure | Differences worth knowing |
| --- | --- | --- |
| SQS standard | Queue Storage | Simple, cheap, high volume. |
| SQS FIFO, SNS + SQS fan-out | Service Bus (queues, topics, sessions) | Pick Service Bus as soon as you need ordering, transactions or dead-lettering. |
| SNS | Service Bus topics or Event Grid | No built-in SMS or bulk email, use a partner (SendGrid, Twilio...). |
| EventBridge | Event Grid | |
| Kinesis Data Streams | Event Hubs | |
| Data Firehose | Event Hubs Capture, Stream Analytics, Fabric eventstreams | |
| MSK | Event Hubs Kafka endpoint | Kafka-compatible protocol, not a real Kafka cluster. |
| Managed Service for Apache Flink | Stream Analytics, Fabric eventstreams | Stream Analytics uses a SQL-like language. |
| Amazon MQ | Service Bus (JMS 2.0 on Premium) | |
| API Gateway | API Management | |
| AppFlow | Logic Apps, Data Factory connectors | |
| SES | No equivalent | Partners in the Marketplace, or Microsoft 365 High Volume Email for internal mail. |

## Monitoring, management and security

| AWS | Azure | Differences worth knowing |
| --- | --- | --- |
| CloudWatch (metrics, logs, alarms) | Azure Monitor + Log Analytics | Logs are queried in KQL. |
| X-Ray | Application Insights | |
| CloudTrail | Activity log | Data-plane activity goes to resource logs (diagnostic settings). |
| AWS Config | Azure Policy + Resource Graph change analysis | |
| Systems Manager | Azure Automation, Update Manager, Azure Arc | |
| Trusted Advisor, Compute Optimizer | Azure Advisor | |
| Cost Explorer, Budgets, CUR | Cost Management + Billing | |
| Health Dashboard | Service Health, Resource Health | |
| CloudFormation | ARM templates, Bicep, deployment stacks | |
| CDK | Bicep, Terraform, Pulumi | No first-party equivalent that uses general-purpose languages. |
| CodePipeline, CodeBuild, CodeDeploy | Azure DevOps Pipelines, GitHub Actions | |
| AWS CLI, CloudShell | Azure CLI, Azure PowerShell, Cloud Shell | |
| Security Hub, Inspector | Microsoft Defender for Cloud | |
| GuardDuty | Microsoft Sentinel, Defender for Cloud threat protection | |
| Macie, Lake Formation, Glue Data Catalog | Microsoft Purview | |
| Artifact | Service Trust Portal | |
| Elastic Disaster Recovery | Azure Site Recovery | |
| Application Discovery Service, Migration Hub | Azure Migrate | |
| Marketplace | Microsoft Marketplace | |

## Analytics and AI

| AWS | Azure | Differences worth knowing |
| --- | --- | --- |
| Glue (ETL) | Azure Data Factory, Data Factory in Fabric | |
| MWAA (Airflow) | Apache Airflow jobs in Fabric | |
| EMR | Azure Databricks, Fabric Data Engineering (Spark) | |
| Redshift | Fabric Data Warehouse, Databricks SQL | |
| Athena | Fabric lakehouse SQL endpoint, Databricks SQL | |
| OpenSearch (logs) | Azure Data Explorer, Fabric Eventhouse | |
| OpenSearch (app search), Kendra | Azure AI Search | |
| QuickSight | Power BI | |
| Managed Grafana | Azure Managed Grafana | |
| Bedrock | Microsoft Foundry | |
| SageMaker | Azure Machine Learning | |
| Rekognition | Foundry multimodal models, AutoML for images | No single equivalent. |
| Textract | Document Intelligence | |
| Comprehend | Azure Language | |
| Translate | Azure Translator | |
| Polly / Transcribe | Azure Speech (text to speech / speech to text) | |
| Lex | Conversational language understanding | |
| IoT Core | IoT Hub | |
| IoT Greengrass | IoT Edge | |
| IoT TwinMaker | Azure Digital Twins | |

## Sources

- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/accounts
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/compute
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/storage
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/databases
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/networking
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/messaging
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/analytics
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/data-ai
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/regions-zones
