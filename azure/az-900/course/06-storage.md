---
tags:
  - azure
  - az-900
  - d2-architecture-services
status: to-review
source: microsoft-learn
---

# Azure storage services

This lesson covers how Azure stores data: the storage account, the services it exposes, blob access tiers, redundancy options and the tools for moving or migrating data into Azure. Storage questions on AZ-900 are mostly scenario-based ("which tier", "which redundancy", "which tool"), so the goal is to match each option to the problem it solves.

## Exam objectives covered

- Compare Azure Storage services
- Describe storage tiers
- Describe redundancy options
- Describe storage account options and storage types
- Identify options for moving files, including AzCopy, Azure Storage Explorer, and Azure File Sync
- Describe migration options, including Azure Migrate and Azure Data Box

## Storage accounts and account types

A storage account is the Azure resource that holds your blobs, file shares, queues and tables. It gives your data a unique namespace that is reachable from anywhere over HTTP or HTTPS. Think of it as a building with one street address and several departments inside: the address is the account name, and each department (blob, file, queue, table) has its own door.

### Account types

You pick the account type when you create the account, and you can't change it afterwards. To move to another type you create a new account and copy the data across. The type decides which services and which redundancy options you get.

| Account type | Supported services | Redundancy options | Typical use |
| --- | --- | --- | --- |
| Standard general-purpose v2 | Blob Storage (including Data Lake Storage), Queue Storage, Table Storage, Azure Files | LRS, GRS, RA-GRS, ZRS, GZRS, RA-GZRS | The default choice, recommended for most scenarios |
| Premium block blobs | Blob Storage (including Data Lake Storage) | LRS, ZRS | High transaction rates, small objects, consistently low latency |
| Premium file shares | Azure Files | LRS, ZRS | High-performance file shares, and the type to pick if you need NFS shares |
| Premium page blobs | Page blobs only | LRS (see note) | Page blob workloads |

Premium accounts run on solid-state drives (SSDs) for low latency and high throughput. Standard general-purpose v2 is the only type that offers every redundancy option, including the geo-redundant ones.

The Learn module and the redundancy documentation list LRS only for premium page blobs, while a footnote in the current storage account overview also mentions ZRS. For the exam, remember LRS.

Older account types (general-purpose v1 and legacy Blob Storage accounts) are retired or scheduled for retirement, and classic (ASM) storage accounts were retired on 31 August 2024. Microsoft recommends upgrading existing accounts to general-purpose v2.

### Naming rules and endpoints

A storage account name must:

- Be between 3 and 24 characters long.
- Contain only lowercase letters and numbers.
- Be unique across all of Azure, because it becomes part of a public URL.

Each service gets its own endpoint built from the account name:

| Service | Standard endpoint |
| --- | --- |
| Blob Storage | `https://<account>.blob.core.windows.net` |
| Static website (Blob Storage) | `https://<account>.web.core.windows.net` |
| Data Lake Storage | `https://<account>.dfs.core.windows.net` |
| Azure Files | `https://<account>.file.core.windows.net` |
| Queue Storage | `https://<account>.queue.core.windows.net` |
| Table Storage | `https://<account>.table.core.windows.net` |

A blob URL then looks like `https://mystorageaccount.blob.core.windows.net/mycontainer/myblob`. By default a subscription can hold 250 storage accounts with standard endpoints per region, and up to 1,000 with a quota increase.

All data written to a storage account is encrypted on the service side automatically. Billing depends on region, account type, access tier, capacity used, redundancy, transactions and data egress (data leaving an Azure region).

## Azure Storage services compared

Azure Storage groups five core data services. Four of them live inside a storage account. Managed disks are the exception: they are attached to virtual machines and aren't part of a storage account.

| Service | What it stores | Access | Typical scenario |
| --- | --- | --- | --- |
| Azure Blobs | Unstructured objects (text or binary), very large volumes | HTTP or HTTPS, REST API, SDKs, CLI, PowerShell | Images served to a browser, video streaming, backups, archives, data for analytics |
| Azure Files | Fully managed file shares | SMB and NFS protocols | Replacing or extending an on-premises file server, shared configuration files |
| Azure Queues | Messages (up to 64 KB each, millions per queue) | Authenticated HTTP or HTTPS calls | Decoupling application components, triggering background work with Azure Functions |
| Azure Disks | Block-level volumes for VMs (managed disks) | Attached to a VM | OS and data disks for Azure virtual machines |
| Azure Tables | Structured, non-relational (NoSQL) data | Authenticated calls from cloud or hybrid apps | Large sets of key-attribute records without a fixed schema |

A few details the exam likes:

- Blob Storage also underpins Data Lake Storage Gen2, which adds big data analytics features through a hierarchical namespace.
- SMB Azure file shares work from Windows, Linux and macOS clients. NFS shares work from Linux or macOS clients.
- Azure file shares can be mounted at the same time by cloud and on-premises machines, and SMB shares can be cached on Windows Servers with Azure File Sync.

## Blob access tiers

Data is usually hot when it is new and goes cold as it ages. Access tiers let you pay less for storage when you read data less often, in exchange for higher access costs. A useful analogy is a house: the hot tier is the kitchen counter (instant, expensive space), the cool and cold tiers are the cupboard and the garage, and the archive tier is an off-site storage unit you have to drive to.

| Tier | Online or offline | Minimum retention | Time to first byte | Availability | Example |
| --- | --- | --- | --- | --- | --- |
| Hot | Online | None | Milliseconds | 99.9% | Images for a live website |
| Cool | Online | 30 days | Milliseconds | 99% | Customer invoices, short-term backups |
| Cold | Online | 90 days | Milliseconds | 99% | Older data still needed instantly on rare occasions |
| Archive | Offline | 180 days | Hours | 99% | Long-term backups, compliance archives |

How the costs move:

- Storage cost per gigabyte goes down as the tier gets cooler. Archive is the cheapest place to keep data.
- Access and transaction costs go up as the tier gets cooler. Archive is the most expensive to read.
- If you delete, overwrite or move a blob before its minimum retention period ends, you pay a prorated early deletion charge. For example, a blob deleted 21 days after moving to cool is charged for the remaining 9 days.

Rules worth memorising:

- You can set hot, cool or cold as the default access tier of the account. Archive can't be the account default.
- You can set any of the four tiers on an individual blob, at upload time or later.
- A new general-purpose v2 account uses hot as its default tier unless you change it.
- Archived blobs can't be read or modified until they are rehydrated to an online tier, which can take up to 15 hours.
- The archive tier is supported only on LRS, GRS and RA-GRS accounts, not on ZRS, GZRS or RA-GZRS.
- Access tiers apply to block blobs only, not to append or page blobs.
- Lifecycle management policies can move blobs to cooler tiers or delete them automatically based on rules.

Current documentation also lists a smart tier (automatic moves between hot, cool and cold) and a turbo tier in preview. Neither is in the Learn module.

## Redundancy options

Azure Storage always keeps several copies of your data. Redundancy choices answer three questions:

1. How is data copied inside the primary region (one datacentre or several zones)?
2. Is it also copied to a secondary region far away?
3. Can applications read the secondary copy before a failover happens?

### Inside the primary region

Data is always stored three times in the primary region.

- Locally redundant storage (LRS) keeps the three copies in a single datacentre. It is the cheapest option and protects against drive, server and rack failures, but a fire or flood in that datacentre could make all copies unavailable or lose them.
- Zone-redundant storage (ZRS) writes the copies synchronously across three or more availability zones in the region. If one zone goes down, data stays available for reads and writes. Microsoft recommends ZRS for high availability within a region and for data that must stay in one region for governance reasons.

### Copying to a secondary region

The secondary region is the paired region of the primary, chosen by Azure. You can't pick it.

- Geo-redundant storage (GRS) uses LRS in the primary region, then copies data asynchronously to the secondary region, where it is again stored with LRS.
- Geo-zone-redundant storage (GZRS) uses ZRS in the primary region, then copies data asynchronously to the secondary region, where it is stored with LRS. Microsoft recommends it for applications that need high consistency, durability, availability and resilience for disaster recovery.

Because geo-replication is asynchronous, a regional disaster can lose the most recent writes. The gap between the last write in the primary and the last write in the secondary is the recovery point objective (RPO). The Learn module says Azure Storage typically has an RPO under 15 minutes with no SLA, and the current documentation adds an optional Geo priority replication feature that guarantees an RPO of 15 minutes or less for block blobs.

### Read access to the secondary region

With plain GRS or GZRS, the secondary copy can't be read until you fail over. The read-access variants, RA-GRS and RA-GZRS, let applications read from the secondary at any time through a separate endpoint (the account name with `-secondary` appended). Remember that the secondary might be slightly behind the primary. Azure Files doesn't support RA-GRS or RA-GZRS.

### Summary table

| Option | Copies in primary | Secondary region | Readable secondary | Durability over a year | Survives |
| --- | --- | --- | --- | --- | --- |
| LRS | 3 in one datacentre | No | No | At least 11 nines | Drive, server or rack failure |
| ZRS | 3 across zones | No | No | At least 12 nines | Loss of a datacentre or zone |
| GRS | 3 in one location (LRS) | Yes, LRS | No (after failover only) | At least 16 nines | Regional outage, after failover |
| RA-GRS | 3 in one location (LRS) | Yes, LRS | Yes | At least 16 nines | Regional outage, with reads continuing |
| GZRS | 3 across zones (ZRS) | Yes, LRS | No (after failover only) | At least 16 nines | Zone loss and regional outage |
| RA-GZRS | 3 across zones (ZRS) | Yes, LRS | Yes | At least 16 nines | Zone loss and regional outage, with reads continuing |

"11 nines" means 99.999999999%. Redundancy protects against hardware and site failures, not against someone deleting or overwriting data: deletions are applied to every copy.

## Moving files with AzCopy, Azure Storage Explorer and Azure File Sync

| Tool | Interface | Direction | Best for |
| --- | --- | --- | --- |
| AzCopy | Command line | One way per command | Scripted or scheduled copies, bulk uploads and downloads |
| Azure Storage Explorer | Graphical desktop app (Windows, macOS, Linux) | Upload, download, copy between accounts | Browsing and managing storage without writing commands |
| Azure File Sync | Agent on Windows Server | Bi-directional sync | Keeping on-premises Windows file servers in sync with Azure Files |

### AzCopy

AzCopy is a command-line utility for copying blobs or files to, from or between storage accounts. AzCopy v10 is the supported version, and it runs on Windows, Linux and macOS. It can also copy data from Amazon S3 and (in preview) Google Cloud Storage into Azure Storage. You authorise it either with Microsoft Entra ID or with a shared access signature (SAS) token appended to the URL.

AzCopy has a `sync` command, but synchronisation is one-way only: you choose a source and a destination and AzCopy copies in that direction. It doesn't merge changes from both sides.

For migrations above 1 TB, the current AzCopy documentation points to Azure Storage Mover, a managed service built for high-scale transfers.

### Azure Storage Explorer

Storage Explorer is a free standalone app with a graphical interface for managing blobs, files, queues and tables. It runs on Windows, macOS and Linux and uses AzCopy behind the scenes for file and blob transfers. You can upload, download and move data between storage accounts without typing commands.

### Azure File Sync

Azure File Sync centralises file shares in Azure Files while keeping the speed and compatibility of a local Windows file server. You install the Azure File Sync agent on Windows Server, register the server with a Storage Sync Service in Azure, and link a server folder to an Azure file share through a sync group. Changes then flow in both directions.

What it gives you:

- Local access with any protocol Windows Server offers, including SMB, NFS and FTPS.
- As many server caches around the world as you need, all kept consistent through the Azure file share.
- Cloud tiering, which keeps frequently used files on the local server and leaves rarely used files in Azure until someone opens them.
- Fast recovery after a server failure, by installing the agent on a new server and letting the namespace download from Azure.

## Migration options with Azure Migrate and Azure Data Box

Azure offers two broad ways to bring data and workloads in: online migration through Azure Migrate, and offline bulk transfer with Azure Data Box.

### Azure Migrate

Azure Migrate is a free hub for planning and running a migration from an on-premises datacentre (or another cloud) to Azure. It gives you a single portal to discover, assess and migrate workloads, and tracks progress in one place.

It supports the full journey:

- Discovery, using a lightweight appliance deployed on-premises, a collector for restricted networks, or an imported inventory.
- Business cases comparing on-premises total cost of ownership with Azure.
- Assessments covering Azure readiness, right-sizing, cost estimates and dependency analysis between servers.
- Migration of servers (VMware, Hyper-V, physical servers and VMs from other clouds), databases and web apps, with Microsoft and partner tools.

Integrated tools include Discovery and Assessment, Migration and modernisation (server migration), Data Migration Assistant, Azure Database Migration Service, App Service Migration Assistant and Azure Data Box. Independent software vendor (ISV) tools also plug into the hub.

Current Microsoft documentation now calls the service Azure Catalyst (formerly Azure Migrate). The exam objectives still use the name Azure Migrate.

### Azure Data Box

Azure Data Box is a physical transfer service. Microsoft ships you a rugged, tamper-resistant storage device, you copy data onto it over your local network, and you ship it back. Microsoft then uploads the data to your storage account. Export works the other way round. The Data Box service in the Azure portal tracks the whole order.

It fits when you have a lot of data and limited or no network connectivity. The current documentation says it is suited to transfers larger than 40 TB. Typical uses:

- A one-time migration, such as moving a media library from tape or a VM farm to Azure.
- An initial bulk "seed" transfer followed by incremental transfers over the network.
- Periodic uploads of large data sets generated in remote sites.
- Exporting data from Azure for disaster recovery, security or regulatory reasons, or to move to another provider.

Data on the device is protected with AES 256-bit encryption, and the device is unlocked with a password from the Azure portal. After an import, the disks are wiped following NIST 800-88r1 guidelines. For an export, they are erased once the device is back at the Azure datacentre.

The Learn module describes a single device with 80 TB of usable capacity. Current documentation describes next-generation Data Box devices with 120 TB and 525 TB of usable capacity, notes that Data Box Heavy is retired, and says the 80 TB device is being retired in regions as the new devices become available.

## Coming from AWS

Microsoft's comparison maps Blob Storage to Amazon S3 and Azure managed disks to Amazon EBS (managed disks sit outside a storage account). Azure Files plays the role of Amazon EFS or FSx for Windows File Server, and Table Storage is compared with SimpleDB and DynamoDB. For tiers, cool maps to S3 Standard-Infrequent Access, cold to S3 Glacier Instant Retrieval, and archive to S3 Glacier Flexible Retrieval and Deep Archive. Azure Data Box is the equivalent of AWS Snowball Edge, and Azure File Sync is listed against AWS DataSync and Storage Gateway File Gateway. S3 presigned URLs correspond to shared access signatures in Azure.

## Exam tips

- When a question mentions data that must survive the loss of a whole region, the answer is GRS or GZRS (or their RA variants), never LRS or ZRS.
- Watch for the word "read" in the secondary region. Only RA-GRS and RA-GZRS allow reads from the secondary without a failover.
- Archive can't be the default access tier of an account, and an archived blob must be rehydrated (up to 15 hours) before it can be read.
- Learn the minimum retention periods as 30, 90 and 180 days for cool, cold and archive. Hot has none.
- AzCopy sync is one-way, while Azure File Sync is bi-directional. Questions often test this difference.
- If a scenario describes a slow or missing internet link and tens of terabytes or more, the answer is Azure Data Box, not AzCopy.
- Storage account names are globally unique, 3 to 24 characters, lowercase letters and numbers only. Answers with capitals or hyphens are wrong.
- Standard general-purpose v2 is the only account type that supports all six redundancy options.

## Check yourself

1. A company keeps monthly payroll exports that are read about twice a year but must be available within milliseconds when needed. Data stays at least four months. Which tier gives the lowest storage cost without making the data offline?
   <details><summary>Answer</summary>The cold tier. It is online with millisecond access and has a 90-day minimum retention, which the four-month retention satisfies. Archive would be cheaper to store but is offline and needs hours to rehydrate.</details>

2. An application must keep reading its data even if the entire primary region goes down, without waiting for a failover. It must also survive the loss of a single availability zone with no interruption to writes. Which redundancy option fits best?
   <details><summary>Answer</summary>RA-GZRS. ZRS in the primary handles a zone failure for both reads and writes, and read access to the secondary region keeps reads working during a regional outage.</details>

3. You try to create a storage account named `Contoso-Data-2026`. Why does it fail?
   <details><summary>Answer</summary>Storage account names can contain only lowercase letters and numbers, between 3 and 24 characters. Capitals and hyphens aren't allowed.</details>

4. A branch office has a Windows file server and slow storage hardware. The company wants all branches to share the same files, keep fast local access for frequently used files and store the rest in Azure. Which tool should it use?
   <details><summary>Answer</summary>Azure File Sync with cloud tiering. It syncs the local server with an Azure file share in both directions and keeps only frequently accessed files on the local disk.</details>

5. A research lab must move 300 TB of data to Azure, and its internet connection would take months to upload it. What should it use?
   <details><summary>Answer</summary>Azure Data Box. Microsoft ships a device, the lab copies data locally and ships the device back, and Microsoft uploads the data to the storage account.</details>

6. A developer wants a nightly scheduled job that copies new files from a local folder to a blob container. Which tool fits?
   <details><summary>Answer</summary>AzCopy. It is a command-line tool that can be scripted and scheduled. Storage Explorer is graphical and meant for interactive use.</details>

7. You plan to use the archive tier for old backups in an account configured with ZRS. What problem will you hit?
   <details><summary>Answer</summary>The archive tier isn't supported on ZRS, GZRS or RA-GZRS accounts. You need an LRS, GRS or RA-GRS account.</details>

8. Before moving 400 on-premises VMware servers to Azure, management wants a cost estimate, right-sizing recommendations and a map of dependencies between servers. Which service provides this?
   <details><summary>Answer</summary>Azure Migrate (now named Azure Catalyst in current documentation). Its discovery and assessment tools provide readiness, sizing, cost estimates and dependency analysis.</details>

## Sources

- https://learn.microsoft.com/en-us/credentials/certifications/resources/study-guides/az-900
- https://learn.microsoft.com/training/modules/describe-azure-storage-services/
- https://learn.microsoft.com/training/modules/describe-azure-storage-services/1-introduction
- https://learn.microsoft.com/training/modules/describe-azure-storage-services/2-accounts
- https://learn.microsoft.com/training/modules/describe-azure-storage-services/3-redundancy
- https://learn.microsoft.com/training/modules/describe-azure-storage-services/4-describe-azure-storage-services
- https://learn.microsoft.com/training/modules/describe-azure-storage-services/6-identify-azure-data-migration-options
- https://learn.microsoft.com/training/modules/describe-azure-storage-services/7-identify-azure-file-movement-options
- https://learn.microsoft.com/training/modules/describe-azure-storage-services/9-summary
- https://learn.microsoft.com/en-us/azure/storage/common/storage-account-overview
- https://learn.microsoft.com/en-us/azure/storage/blobs/access-tiers-overview
- https://learn.microsoft.com/en-us/azure/storage/common/storage-redundancy
- https://learn.microsoft.com/en-us/azure/storage/common/storage-use-azcopy-v10
- https://learn.microsoft.com/azure/storage/storage-explorer/vs-azure-tools-storage-manage-with-storage-explorer
- https://learn.microsoft.com/azure/storage/common/storage-explorers
- https://learn.microsoft.com/en-us/azure/storage/file-sync/file-sync-introduction
- https://learn.microsoft.com/en-us/azure/migrate/migrate-services-overview
- https://learn.microsoft.com/en-us/azure/databox/data-box-overview
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/storage
