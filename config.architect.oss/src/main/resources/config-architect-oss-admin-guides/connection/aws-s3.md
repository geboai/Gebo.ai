# Gebo.ai: AWS S3 connection guide

Index the files of Amazon S3 buckets, and of S3-compatible storage, in Gebo.ai knowledge bases

The guide writes http://localhost:12999 as the address of Gebo.ai, the one of a local installation: use the address of this installation in its place.

## How to use this guide

The guide has four parts, to be followed in order:

| Part | Where | Who | Result |
| --- | --- | --- | --- |
| **A** | the external system (vendor) | its administrator | an account and a credential (key, token, secret) for Gebo.ai |
| **B** | Gebo.ai > Setup | Gebo.ai administrator | the external system configured and its connection tested |
| **C** | Gebo.ai > Admin > Knowledge bases & projects | Gebo.ai administrator | a data source published in a knowledge base, verified in the chat |
| **D** | both | both | troubleshooting: symptom, cause, fix, and tests |

Conventions: **bold** marks the exact labels of buttons, menus and fields as they appear on screen; `monospaced text` marks values to type, addresses and commands; *italics* mark page titles and quoted messages. Replace the example values (`your-company`, `gebo-reader`, `example...`) with yours.

## Overview

The AWS S3 integration reads the objects of Amazon S3 buckets, or of an S3-compatible storage server such as MinIO or Ceph, and turns them into documents of a Gebo.ai knowledge base. Once published, the chat answers questions with those files and cites them.

| Item | Details |
| --- | --- |
| What Gebo.ai reads | The objects of the buckets, folders (key prefixes) or single files you select. S3 has no real folders: Gebo.ai shows the key prefixes ending with `/` as folders. Access is read-only: Gebo.ai never writes or deletes anything in S3. |
| Credential | A long-term **access key** of an IAM user: **access key ID** (`AKIA...`) and **secret access key**, plus the **AWS region** of the buckets. |
| Not supported | Temporary credentials (session tokens, keys starting with `ASIA`), assuming an IAM role, single sign-on (IAM Identity Center) profiles. Objects encrypted with customer-provided keys (SSE-C). Requester Pays buckets. |
| Permissions | `s3:ListAllMyBuckets` (connection test and bucket list), `s3:ListBucket` (folders), `s3:GetObject` (files); `kms:Decrypt` for buckets encrypted with a customer managed KMS key. |
| Region | One region per Gebo.ai system: every bucket you index must be in the region you choose. Buckets of several regions need one system per region. |
| S3-compatible storage | Optional **Custom S3 endpoint** (MinIO, Ceph and similar servers), addressed in *path style* (`https://endpoint/bucket/key`). |
| Live search in the chat | None: the chat uses only the published (indexed) contents of S3. |

> **Security:** Gebo.ai reads everything the IAM user's policy allows. Create a dedicated IAM user with **no console access** and a read-only policy limited to the buckets you want to share. Never use the root user's keys or an administrator's keys.

> **Note:** AWS recommends temporary credentials and IAM users only "for specific use cases not supported by federated users". Gebo.ai needs a long-term access key, so AWS also asks you to "establish procedures to update access keys": see A.8.

#### Before you start

- An AWS administrator who can create IAM policies, users and access keys (Part A).
- The names of the buckets to share and their **region** (A.6).
- A Gebo.ai administrator account and the Gebo.ai address (`http://localhost:12999` in this guide).
- Outbound HTTPS (port 443) from the Gebo.ai server to `s3.<region>.amazonaws.com`, or to the address of your S3-compatible server.

## Part A. In AWS: policy, IAM user and access key

### A.1 Who does what

| Step | Where | Who |
| --- | --- | --- |
| A.2 Create the read-only policy | IAM console `https://console.aws.amazon.com/iam/` | IAM administrator |
| A.3 Check the policy (optional) | IAM Policy Simulator | IAM administrator |
| A.4 Create the IAM user | IAM console | IAM administrator |
| A.5 Create the access key | IAM console | IAM administrator |
| A.6 Find the bucket region | S3 console `https://s3.console.aws.amazon.com/s3/buckets` | anyone who can see the buckets |

> **Note:** The AWS documentation pages for these console steps have no screenshots, so this part describes each screen in words, with the exact menu names. For MinIO and other S3-compatible servers, skip to A.9.

### A.2 Create the read-only policy

1. Sign in to the IAM console `https://console.aws.amazon.com/iam/`. In the left pane choose **Policies**, then **Create policy**.
2. In the **Policy editor** choose **JSON** and replace its content with the policy below. Replace `company-docs` and `company-archive` with your bucket names (list as many as you need).

```
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Sid": "GeboListAllBucketsForTestAndTree",
      "Effect": "Allow",
      "Action": "s3:ListAllMyBuckets",
      "Resource": "*"
    },
    {
      "Sid": "GeboListBucketContents",
      "Effect": "Allow",
      "Action": "s3:ListBucket",
      "Resource": ["arn:aws:s3:::company-docs", "arn:aws:s3:::company-archive"]
    },
    {
      "Sid": "GeboReadObjects",
      "Effect": "Allow",
      "Action": "s3:GetObject",
      "Resource": ["arn:aws:s3:::company-docs/*", "arn:aws:s3:::company-archive/*"]
    }
  ]
}
```

3. Resolve the validation warnings shown under the editor, if any, and click **Next**.
4. On **Review and create** type the **Policy name**, for example `GeboAiS3ReadOnly`, and an optional **Description**. Click **Create policy**. Reference: Create IAM policies (console) (https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_create-console.html).

| Statement | Why Gebo.ai needs it |
| --- | --- |
| `s3:ListAllMyBuckets` on `"*"` | The connection test of **Create** and **Save** lists the buckets, and the tree of Part C starts from that list. This action cannot be limited to some buckets: without it **Create fails**, the most common surprise. |
| `s3:ListBucket` on `arn:aws:s3:::bucket` | Opening folders in the tree and walking them during the publication. It goes on the **bucket** ARN, without `/*`. |
| `s3:GetObject` on `arn:aws:s3:::bucket/*` | Reading the files (and the details of a single selected file). It goes on the **object** ARN, with `/*`. |

> **Important:** Because of `s3:ListAllMyBuckets`, the Gebo.ai tree shows **every bucket of the AWS account**, also those the policy does not allow. Selecting one of those buckets fails later. Tell the Gebo.ai administrators which buckets are allowed.
> Buckets of **another AWS account** are not in that list (it holds only the buckets owned by the key's account), so they cannot be chosen in the tree.

#### Limit the access to one folder (prefix)

To share only a folder, for example `reports/` of the bucket `company-docs`, replace the second and third statements with these two. The `s3:prefix` condition limits which key names may be listed (Bucket policy examples using condition keys (https://docs.aws.amazon.com/AmazonS3/latest/userguide/amazon-s3-policy-keys.html)).

```
    {
      "Sid": "GeboListOnlyReports",
      "Effect": "Allow",
      "Action": "s3:ListBucket",
      "Resource": "arn:aws:s3:::company-docs",
      "Condition": { "StringLike": { "s3:prefix": ["", "reports/*"] } }
    },
    {
      "Sid": "GeboReadOnlyReports",
      "Effect": "Allow",
      "Action": "s3:GetObject",
      "Resource": "arn:aws:s3:::company-docs/reports/*"
    }
```

- Keep the empty prefix `""` in the list: the Gebo.ai tree opens a bucket by listing its top level. Without `""` the bucket cannot be opened in the tree at all, and you cannot reach the folder.
- With `""` the top level of the bucket shows its folder names, but only `reports/` can be opened. In Part C select the **reports** folder, not the whole bucket: the other folders would fail during the publication.
- For a deeper folder allow every level above it, for example `""`, `"dept/"` and `"dept/reports/*"`.

#### Buckets encrypted with a KMS key

Objects encrypted with **SSE-S3** (the S3 default) need nothing else. For **SSE-KMS** with a customer managed key add this statement, and allow the user in the key policy of that KMS key: "To download objects ... the `kms:Decrypt` permission on the KMS key is required" (Troubleshoot 403 errors (https://docs.aws.amazon.com/AmazonS3/latest/userguide/troubleshoot-403-errors.html)).

```
    {
      "Sid": "GeboDecryptSseKms",
      "Effect": "Allow",
      "Action": "kms:Decrypt",
      "Resource": "arn:aws:kms:<region>:<account-id>:key/<key-id>"
    }
```

> **Warning:** Objects encrypted with **customer-provided keys (SSE-C)** cannot be read by Gebo.ai: they require the encryption key in every request. Archived objects (S3 Glacier Flexible Retrieval, Glacier Deep Archive, the Archive tiers of Intelligent-Tiering) cannot be read until they are **restored**: exclude their folders or restore them first.

### A.3 Check the policy with the Policy Simulator (optional)

1. Open the IAM **Policy Simulator** (link in the IAM console, or see Testing IAM policies (https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_testing-policies.html)). After A.4 select the user `gebo-ai-s3-reader` as identity; before, use the custom mode with the policy text.
2. Click **Add actions** and add the S3 actions `ListAllMyBuckets`, `ListBucket` and `GetObject` (and KMS `Decrypt` if needed), with your bucket and object ARNs as resources.
3. Click **Simulate**: every action must be *allowed*. An action *denied* means a missing statement, a wrong ARN or an explicit deny in another policy.

### A.4 Create the IAM user

1. IAM console > **Users** > **Create user**.
2. On **Specify user details** type the **User name**, for example `gebo-ai-s3-reader`. Leave the console access **off**: this user only signs API calls. Click **Next**.
3. On **Set permissions** choose **Attach policies directly**, search for `GeboAiS3ReadOnly` and tick it (or choose **Add user to group** with a group that has the policy). Click **Next**.
4. Add tags if you use them, click **Create user**, then **View user**.

The AWS example on Create an IAM user for workloads that can't use IAM roles (https://docs.aws.amazon.com/IAM/latest/UserGuide/getting-started-workloads.html) attaches *PowerUserAccess*: do **not** do that for Gebo.ai; the same page says to "consider using a more restrictive policy". To attach the policy to an existing user: **Policies** > select the policy > **Actions** > **Attach** > select the user > **Attach policy**.

### A.5 Create the access key

1. IAM console > **Users** > click `gebo-ai-s3-reader` > tab **Security credentials** > section **Access keys** > **Create access key**. If the button is disabled the user already has two keys, the maximum: "Each IAM user can have two access keys".
2. On **Access key best practices & alternatives** choose the use case, for example **Third-party service** or **Application running outside AWS** (or **Other**), confirm the recommendation and click **Next**.
3. Optionally type a **Description tag value**, for example `gebo.ai ingestion`, and click **Create access key**.
4. On **Retrieve access keys** copy the **Access key** (`AKIA...`), click **Show** next to the **Secret access key** and copy it, or click **Download .csv file**. "This is your only time to view or download the newly created access key and you cannot recover it."
5. Command-line alternative:

```
aws iam create-access-key --user-name gebo-ai-s3-reader
```

Reference: How an IAM administrator can manage IAM user access keys (https://docs.aws.amazon.com/IAM/latest/UserGuide/access-keys-admin-managed.html).

> **Security:** The secret access key is a password. Do not send it by e-mail or chat, and delete the `.csv` file once the key is stored in Gebo.ai (Gebo.ai keeps it encrypted).

### A.6 Find the region of the buckets

1. Open the S3 console `https://s3.console.aws.amazon.com/s3/buckets`: the bucket list has an **AWS Region** column. Or open the bucket > **Properties** > **Bucket overview**.
2. Command-line alternative:

```
aws s3api get-bucket-location --bucket company-docs
```

> **Important:** Every bucket you index through one Gebo.ai system must be in the **region** you choose for that system. A bucket of another region is listed in the tree, and the connection test passes, but opening or reading it fails with a redirect error ("The bucket that you are attempting to access must be addressed using the specified endpoint"). For buckets in several regions create one Gebo.ai system per region.

### A.7 Test the key before using it

With the AWS CLI version 2, on any computer. Each command does what one Gebo.ai step does:

```
aws configure --profile gebo
#   paste the access key ID, the secret access key, the region (for example eu-west-1), json
 
aws sts get-caller-identity --profile gebo
#   the key is valid: shows arn:aws:iam::<account>:user/gebo-ai-s3-reader
 
aws s3api list-buckets --profile gebo
#   = the Gebo.ai connection test and the tree roots (s3:ListAllMyBuckets)
 
aws s3api list-objects-v2 --bucket company-docs --delimiter / --profile gebo
#   = opening a bucket in the tree (s3:ListBucket)
 
aws s3api head-object --bucket company-docs --key reports/a.pdf --profile gebo
#   = a single selected file (s3:GetObject)
 
aws s3 cp s3://company-docs/reports/a.pdf . --profile gebo
#   = reading a file during the publication (s3:GetObject, kms:Decrypt)
```

For an S3-compatible server add `--endpoint-url https://minio.your-company.com:9000` to each command. Reference: Configuration and credential file settings (https://docs.aws.amazon.com/cli/latest/userguide/cli-configure-files.html).

### A.8 Expiry, rotation, revocation

| Topic | Behaviour |
| --- | --- |
| Expiry | Access keys never expire by themselves. |
| Rotation | Create the second key (A.5), store it in Gebo.ai (B.4), then in IAM **Actions** > **Deactivate** the old key, check its **Access key last used**, and finally **Actions** > **Delete** (Update access keys (https://docs.aws.amazon.com/IAM/latest/UserGuide/id-credentials-access-keys-update.html)). |
| Revocation | Deactivating or deleting the key, or detaching the policy, stops Gebo.ai at once: the next publications fail with `InvalidAccessKeyId` or `AccessDenied`. |
| Organization policies | AWS Organizations service control policies (SCP) or resource control policies (RCP) can remove the access without any change in IAM; the AWS message then names the policy type. |

### A.9 S3-compatible servers (MinIO, Ceph...)

- Create an access key on your server. On MinIO: MinIO Console > **Access Keys** > **Create Access Key**; the key and secret are generated; **Restrict beyond user policy** attaches a narrower policy; the secret cannot be retrieved later; click **Create** (MinIO Console: security and access (https://docs.min.io/enterprise/aistor-object-store/administration/console/security-and-access/)).
- The policy needs the same actions as A.2: list the buckets, list a bucket, read the objects.
- Note the **endpoint URL**: scheme, host and port, without bucket name, for example `https://minio.your-company.com:9000`, or `http://minio:9000` for a container on the same Docker network as Gebo.ai.
- Gebo.ai addresses a custom endpoint in **path style** (`https://minio.your-company.com:9000/bucket/key`), which MinIO and Ceph accept. A provider that only accepts virtual-hosted style (`https://bucket.endpoint/key`) will not work: check your provider.
- Gebo.ai still asks for a region: use the region name of your server (MinIO uses `us-east-1` by default).

## Part B. In Gebo.ai: add the AWS S3 system

### B.1 Open Gebo.ai and the Setup area

Every step of this part is done in the Gebo.ai web interface with a Gebo.ai **administrator** account (a user with the ADMIN role). A normal user does not see the Setup and Admin entries of the side menu.

1. Open a browser on a computer that can reach the Gebo.ai server and go to `http://localhost:12999` (the local installation; on a server use its address, for example `https://gebo.your-company.com`).
2. Sign in with the administrator account. The home page is the chat; the side menu on the left lists **Chat**, **Human in the loop**, **Notifications**, **Setup**, **Admin** and **Api Keys/MCP**. If the side menu is collapsed, open it with the menu button (three lines) at the top left.
3. Click **Setup** (address `http://localhost:12999/ui/admin-setup`). The page **Choose a setup section** shows the setup groups as tabs: *Platform*, *AI Models, agents & interoperability*, *Security*, *Enterprise integrations*, *Knowledge & chat*, *External search*. Each tab shows how many of its sections are already completed (for example *5/11*).
4. Open the tab **Enterprise integrations** ("Filesystems and enterprise systems whose contents can be indexed"). A green tick marks the sections that already have at least one system configured; the pencil icon marks those still to do.
5. Click the section **AWS S3 integration** ("Configure Gebo.ai to access your AWS S3 (or S3-compatible) buckets contents"). The page shows the breadcrumb *Setup home > AWS S3 integration*, the link **Back to setup home page** and the panel **Setup AWS S3 systems** with the button **+ AWS S3 system** and the table of the systems already configured.

> **Note:** If the section **AWS S3 integration** is missing from the tab, the module of this integration is not installed in your Gebo.ai edition or deployment: ask whoever installed Gebo.ai.

### B.2 Create the AWS S3 system

Click **+ AWS S3 system**. The dialog **Create AWS S3 system configuration** opens, with the buttons **Create** and **Cancel**.

| Field | Required | What to enter |
| --- | --- | --- |
| **Description** | yes | A name for this system, for example `Company documents buckets` (prefilled "AWS S3 system", max 120 characters). Including the region in the name helps when you have one system per region. |
| **Custom S3 endpoint** | no | **Leave it empty for Amazon S3.** For MinIO, Ceph and other S3-compatible servers: the endpoint URL of A.9, for example `https://minio.your-company.com:9000`, with `https://` or `http://`. Help: "Optional custom S3-compatible endpoint URL. Leave empty to use the standard AWS S3 endpoint for the selected region." |
| **AWS access key id** | yes | The access key ID of A.5 (`AKIA...`). Help: "The AWS access key id used to identify the account (e.g. AKIA...)." |
| **AWS region** | yes | The region of the buckets (A.6), for example `eu-west-1`. The list has 53 region codes and is not in alphabetical order: type the code in the filter box. Help: "Select the AWS region hosting the S3 buckets." |
| **AWS secret access key** | yes | The secret access key of A.5. The field is masked; the eye icon shows it, to check for extra spaces or a truncated paste. Help: "The AWS secret access key that authenticates the account." |

The three credential fields are in the section **AWS connection credentials for Gebo.ai**: "Please provide the AWS access key id, secret access key and region of an IAM identity authorized to read the AWS S3 buckets you want to share with Gebo.ai."

> **Important:** The address you type is used **by the Gebo.ai server**, not by your browser. When Gebo.ai runs in Docker, `localhost` means the Gebo.ai container itself: to reach an S3-compatible server on your own computer use `host.docker.internal` (Docker Desktop), and on the same Docker network use the container name.
> Names that exist only in your PC's hosts file, or that resolve only through a VPN running on your PC, are not known to the Gebo.ai server.

> **Tip:** Fill in all three credential fields before clicking **Create**: the dialog does not stop you when one is empty, and the connection test then fails.

### B.3 Click Create: the connection test

When you click **Create**, Gebo.ai stores the credential as an encrypted **identity** (a secret: only its code is written on the system record), then **tests the connection** to S3: Gebo.ai lists the buckets of the account (`s3:ListAllMyBuckets`). If the test fails the dialog stays open, shows the error and nothing is saved; fix the values and click **Create** again. If the test passes the dialog closes and the system appears in the table with its generated **Config code**.

> **Tip:** Every later **Save** of the system re-runs the same connectivity test. When a save is refused, read the message: the system is not saved precisely because the credential or the address does not work any more.

The identity is stored with the description *AWS S3 <Description> connection secret*. On success Gebo.ai reports **S3 connection successful**, "Found N bucket(s)". The errors the test can show:

| Message | Usual cause |
| --- | --- |
| **S3 connection test failed:** ... "Access Denied" (often "... is not authorized to perform: s3:ListAllMyBuckets ...") | The policy lacks `s3:ListAllMyBuckets` (A.2, first statement). |
| **S3 connection test failed:** ... "The AWS access key ID that you provided does not exist in our records." | Typing error, key deleted or deactivated, key of another AWS partition (China, GovCloud), or a MinIO key without the **Custom S3 endpoint**. |
| **S3 connection test failed:** ... "The request signature that the server calculated does not match the signature that you provided. Check your AWS secret access key and signing method." | Wrong secret access key: extra space, truncated paste, secret of another key. |
| **S3 connection test failed:** ... "The difference between the request time and the server's time is too large." | The clock of the Gebo.ai server is wrong: synchronize it (NTP). |
| **S3 connection test failed** (no AWS text), or "Cannot create S3 client: ..." | Malformed **Custom S3 endpoint** (missing `https://`), endpoint unreachable from the Gebo.ai server, DNS, network or certificate problem. |
| **Cannot access AWS S3** | An unexpected error: read the details and the Gebo.ai log (D.5). |

> **Warning:** The test only lists the buckets. It passes even when the region is not the one of your buckets, or when `s3:ListBucket` and `s3:GetObject` are missing: those problems appear in the tree and in the publication (Part D).

### B.4 Edit the system, rotate the key

In the systems table **Edit system** opens **Editing AWS S3 system**, with the buttons **Save**, **Cancel** and **Delete** and the tab **General settings**. The fields are **Description**, **Unique Code** (read-only), **Custom S3 endpoint** ("... Leave empty to use the standard AWS S3 endpoint for the region defined in the identity.") and **Identity used** (the stored AWS identities, with an action to create a new one). **Save** re-runs the connection test before saving.

A new identity has the fields **AWS access key id**, **AWS secret access key** and **AWS region** ("Select the AWS region hosting the resources this connection is used for."). The region belongs to the identity: to change the region, create a new identity.

#### Rotate the key

1. In IAM create the second access key of the user (A.5).
2. In Gebo.ai, Setup > AWS S3 integration > **Edit system** > *Identity used*: create a new identity with the new key, the secret and the same region, then select it.
3. Click **Save**: the connection test runs with the new key. The data sources keep working: they refer to the system, not to the key.
4. In IAM deactivate, then delete, the old key (A.8).

## Part C. Add a data source to a knowledge base

In Gebo.ai the contents are organized as **knowledge bases**, which contain **projects** (also called items), which contain **data sources**. A data source says *which* contents of a configured system are read, *how often* they are re-checked and *who* can read them in Gebo.ai. This part creates a AWS S3 data source and publishes it, so that its contents are converted, indexed and available to the chat.

### C.1 Open the knowledge bases

1. Side menu **Admin** (address `http://localhost:12999/ui/admin`).
2. Tab **Knowledge bases & projects**. The tree lists the knowledge bases; expand one with the arrow to see its projects.

#### If you need a new knowledge base or project

1. Click **New knowledge base**. In the dialog **Editing a Knowledge base**, tab **General infos**, type the **Description** (for example "Company knowledge base"). Leave **Used embedding models** empty to use the system default embedding model. The tab **Security access settings** says who can use the knowledge base. Click **Save**.
2. Next to the knowledge base click **+ Add item/project**. In **Editing a project or item** type the **Description** (for example "Support and service desk") and click **Save**. The project appears under the knowledge base.

### C.2 Add the AWS S3 data source

1. Expand the knowledge base, find the project and click its **+Add data source** link.
2. In the menu choose **+AWS S3**. The menu lists one entry per kind of source installed (upload files, file systems, the enterprise systems, MCP servers...).
3. The editor **Sharing AWS S3 contents** opens with the project already filled in.

### C.3 Fill in the data source

The editor has the buttons **Save**, **Publish!**, **Cancel** and **Delete**, and the tabs **Settings**, **Security access settings** and **Logs** (enabled after the first save). Tab **Settings**:

| Field | Required | What to enter |
| --- | --- | --- |
| **Description** | yes | A name for the data source, shown in the knowledge base tree and in the citations (max 120 characters). |
| **Unique Code** | read-only | Generated when you save. |
| **Project** | yes | Already filled with the project whose +Add data source you clicked. |
| **AWS S3 system** | yes | The system created in Part B ("Select an AWS S3 system"). It cannot be changed after the first save. |
| **Selected AWS S3 buckets/folders/files** | yes | What to share, chosen in the tree selector below: whole buckets, folders (prefixes) or single files (help "Shared AWS S3 contents"). It cannot be changed after the first save. |
| **Buckets and folders organization criterias** | no | A few sentences telling the AI how these contents are organized (what a folder, project or space means, naming conventions). The model reads it when it searches: good criteria give better answers. |
| **Contents updates checks schedule** | no | When Gebo.ai re-reads the source to pick up new, changed and deleted contents. Default: "Not scheduled: this source is re-read only when it is published by hand". See C.4. |
| **Open zip files** | no | Tick it to read the documents inside zip archives: each file of the archive becomes a document under the archive. Damaged archives, or archives over 4 GB, stay one document. |
| **Contains personal data** | no | Tick it when the contents hold personal data (GDPR/NIS2). Data flows starting from this source are then marked as carrying personal data in the compliance register (Admin > Compliance). |

Example of organization criteria: "Bucket company-docs holds the approved procedures, one folder per department; bucket company-archive holds the signed contracts, one folder per year."

#### Choose the contents in the tree

Click the edit icon (pencil) of **Selected AWS S3 buckets/folders/files**. The dialog **Choose elements** opens and browses S3 **live**, with the credential of the system you chose: you see exactly what that account can see.

- **Refresh** reloads the tree from the remote system.
- **Selected elements** lists what you ticked so far; the x on an element removes it.
- **Filter the loaded elements** filters the nodes already loaded (it does not search the remote system: expand the branches first).
- Expand a node with its arrow and tick the elements to share. Ticking a container (a folder, a space, a project) shares everything inside it, including what will be added later.
- Click **OK** to copy the selection into the form, **Cancel** to discard it.

```
<bucket>                    one root per bucket of the account, also those the policy refuses
 +-- <prefix>/              a "folder": the key prefix up to the next /
 |    +-- <prefix>/
 |    +-- <file.pdf>
 +-- <file.docx>            an object at the top level of the bucket
```

- Choose only buckets that the policy allows (A.2) and that are in the region of the system (A.6): the tree also lists the others, which then fail.
- With a policy limited to a folder, open the bucket and tick that folder, not the bucket.
- Ticking a bucket or a folder shares every object under it, sub-folders included, and the objects added later.
- Empty "folder marker" objects (keys ending with `/`) are not documents and are skipped.

#### What becomes a document

- One document per object of the selected buckets and folders (PDF, Word, Excel, PowerPoint, text, images... read by the document readers); zip files are opened only when **Open zip files** is ticked.
- Large buckets are read page by page (1,000 keys per page) until the end.
- At each new publication only the changed objects are read again; an object deleted in S3 is removed from the knowledge base.

### C.4 Keep the contents up to date (schedule)

By default a data source is read only when you publish it by hand. To re-check it automatically click **Edit schedule** next to *Contents updates checks schedule*. The dialog **When should this source be re-checked?** offers the presets **Never**, **Every hour**, **Nightly**, **Twice a day**, **Working days** and **Once a week**; **Add a rule** combines several rules, and *The week at a glance* shows when the checks will run. Click **Confirm**.

- Hourly, daily and weekly times are resolved in the **time zone of the Gebo.ai server**, shown under the week view (for example *Europe/Rome*).
- A scheduled check reads only what changed: unchanged contents are skipped, changed ones are re-indexed, contents deleted at the source are removed from the knowledge base.
- Choose the frequency with the load on S3 in mind: big sources are better checked at night.

### C.5 Decide who can read the contents in Gebo.ai

Open the tab **Security access settings** of the data source. The fieldset **Who can read its contents** decides which Gebo.ai users and groups see the documents of this source in their chats.

- **As the parent**: the data source follows the list of its project and changes when the project list changes. This is the default.
- **Own list**: choose **Group**, **User** or **Everyone** in *Add*, pick the *Name* and click **Add to the list**; tick **Read** for each entry. With an empty list only the administrators reach the data source.
- The list is applied to the folders and documents **when the source is published**; a later change reaches the documents already indexed at the next publication.

> **Security:** S3 permissions are **not** copied into Gebo.ai: Gebo.ai reads everything the IAM user may read in the selected buckets and folders, and this list is the only thing that decides who reads those documents in Gebo.ai.

### C.6 Save and publish

1. Click **Save**. The data source is stored and appears at once under the project in the knowledge base tree. Nothing is read yet.
2. Click the data source in the tree to open it again, then click **Publish!** ("Saves and let these contents be available in knowledge base for LLMs"). A publication job starts: Gebo.ai reads the selected contents, converts them to text, splits them into chunks and indexes them for semantic and full-text search.
3. The **Publishing log** window follows the job: *Published content configuration*, *Start date/time*, *End date/time* and *Status*. The tab **Processes stats** shows, for each phase (Analyzing documents list, Documents tokenization, Semantic indexing...), the received, processed, error, discarded and deleted documents; the tab **Publication log** lists the messages.
4. Wait for the status **Processed completely**. A status *Not processed completely* or error counts above zero mean that some contents could not be read: open **Publication log** and see Part D.
5. Close the log and expand the data source in the tree: the indexed contents are listed under it.

> **Note:** The screenshots of this section come from an earlier release with a horizontal top menu instead of the side menu; the windows and their contents are unchanged. The tab **Logs** of the data source keeps the history of its ingestion jobs.

### C.7 Check the result in the chat

1. Side menu **Chat** > **Chat with knowledge base**. The default chat profile searches every knowledge base you can access; a chat profile limited to some knowledge bases is configured in *Admin > Rag chat profiles*.
2. Ask a question whose answer is only in the S3 contents you published, for example: "What does the procedure for supplier onboarding say about bank details?" for a procedure stored in the bucket.
3. The answer quotes the contents and cites them. Under the answer, **Found docs** lists the documents used (open them with their link) and **AI Called functions** lists the search tools the AI used.

> **Note:** S3 has no live search in the chat: the AI uses only the contents published in the knowledge bases. An object added to the bucket becomes available after the next publication, by hand or scheduled (C.4).

### C.8 Change or remove the data source

- Open the data source from the tree to change its description, criteria, schedule or access list, then **Save** (and **Publish!** to apply an access-list change to the documents already indexed).
- The system and the selected contents cannot be changed after the first save: to share different contents create another data source.
- **Delete** removes the data source together with its documents, their vectors and its ingestion records. The contents in the remote system are never touched: Gebo.ai only reads.

## Part D. Troubleshooting

### D.1 AWS S3-specific problems

AWS error codes and texts are those of Amazon S3 error responses (https://docs.aws.amazon.com/AmazonS3/latest/developerguide/ErrorResponses.html). For **Create** and **Save** errors see also the table of B.3.

| Symptom | Cause | Fix |
| --- | --- | --- |
| **Create** fails with "Access Denied" | The policy lacks `s3:ListAllMyBuckets` (code `AccessDenied`, 403). | Add the first statement of A.2. |
| "The AWS access key ID that you provided does not exist in our records." (`InvalidAccessKeyId`) | Typing error, key deleted or deactivated, key of another partition, MinIO key without endpoint. | Copy the key again or create a new one (A.5); set the **Custom S3 endpoint** for S3-compatible servers. |
| "The request signature that the server calculated does not match ..." (`SignatureDoesNotMatch`) | Wrong secret access key. | Paste the secret again; check it with the eye icon. |
| "The difference between the request time and the server's time is too large." (`RequestTimeTooSkewed`) | Wrong clock on the Gebo.ai server. | Synchronize the server or container time (NTP). |
| Temporary keys (`ASIA...`) or a role do not work | Gebo.ai accepts only a long-term access key ID and secret: no session token, no role. | Create an IAM user and its access key (A.4, A.5). |
| A bucket is listed in the tree but opening it fails with a redirect (301 `PermanentRedirect`): "The bucket that you are attempting to access must be addressed using the specified endpoint. Send all future requests to this endpoint." | The bucket is in another region than the system. The connection test passed because it only lists buckets. | Set **AWS region** to the bucket's region (new identity, B.4), or create one system per region. |
| "The authorization header that you provided is not valid." (`AuthorizationHeaderMalformed`, 400) | Region mismatch in the request signature, typically a wrong region. | Fix the region (A.6, B.4). |
| A bucket opens in the tree, but its listing fails with "Access Denied" | The policy lacks `s3:ListBucket` on the **bucket** ARN (a common mistake: only `bucket/*` is listed), or the bucket is not one of the allowed buckets. | Add the second statement of A.2 with the bucket ARN without `/*`. |
| A bucket cannot be opened with a policy limited to a folder | The tree lists the top level of the bucket first; the `s3:prefix` condition does not allow the empty prefix. | Add `""` to the allowed prefixes (A.2, *Limit the access to one folder*), then tick the folder, not the bucket. |
| Publication log: "Access Denied" on files | Missing `s3:GetObject` on `bucket/*`; SSE-KMS key without `kms:Decrypt`; an explicit deny in a bucket policy, SCP, RCP or VPC endpoint policy (the AWS message names it, for example "with an explicit deny in a service control policy"). | Fix the policy (A.2); see Troubleshoot 403 errors (https://docs.aws.amazon.com/AmazonS3/latest/userguide/troubleshoot-403-errors.html). |
| "Access Denied" only from the Gebo.ai server | A bucket policy denies requests that do not come from a given VPC endpoint (`aws:SourceVpce`) or IP address (`aws:SourceIp`). | Allow the Gebo.ai server's address or network in the bucket policy. |
| A selected single file reports "not found" but exists | The file was renamed or deleted after the selection; without `s3:ListBucket` S3 answers 403 instead of 404 for missing keys, and such errors carry no detail. | Grant `s3:ListBucket`; select the contents again in a new data source. |
| Archived objects fail: "The operation is not valid for the current state of the object." (`InvalidObjectState`) | The objects are in S3 Glacier Flexible Retrieval, Glacier Deep Archive or an Archive tier of Intelligent-Tiering. | Restore them first, or keep their folders out of the selection. |
| Objects encrypted with customer-provided keys fail (400) | SSE-C objects need the encryption key in every request: not supported. | Store a copy encrypted with SSE-S3 or SSE-KMS. |
| "Access denied due to Requester Pays settings" | Requester Pays buckets are not supported. | Disable Requester Pays on the bucket, or copy the contents to another bucket. |
| Bursts of "Please reduce your request rate." (`SlowDown`, 503) on big buckets | Request rate per prefix exceeded while S3 scales. | Publish again later; split the bucket into several data sources. |
| The connection test fails only for accounts with more than 10,000 buckets | "Unpaginated ListBuckets requests are only supported for AWS accounts set to the default general purpose bucket quota of 10,000." | A limitation of this version for very large accounts. |
| "AWS S3 credentials must be stored as an AWS_CONNECTION secret" | The system points at an identity of another type. | In **Edit system** select an AWS identity. |
| The **Identity used** list shows several identities with the same description | Each refused **Create** may leave its stored identity behind. | Select the latest; unused identities can be deleted by an administrator. |
| Scheduled publications start failing | Key deactivated or deleted, policy detached, SCP or RCP changed. | Run the tests of A.7; rotate the key (B.4). |

### D.2 Network, certificates and general problems

| Symptom | Cause | Fix |
| --- | --- | --- |
| "Unknown host" / the host cannot be resolved | The Gebo.ai server cannot resolve the name (`localhost` from inside Docker, a name only in your PC's hosts file or VPN). | Use a DNS name the server resolves, the container name on a shared Docker network, or `host.docker.internal` for a service on the Docker host. Test from the server (D.3). |
| "Cannot connect" / connection refused / timeout | Wrong port, firewall, the S3 server down, an outbound proxy is required. | Test the address with curl from the Gebo.ai server or container (D.3). For a corporate proxy start Gebo.ai with `-Dhttps.proxyHost=proxy.your-company.com -Dhttps.proxyPort=3128 -Dhttp.nonProxyHosts="localhost\|*.internal"` in `JAVA_TOOL_OPTIONS`. |
| TLS error: "PKIX path building failed" / "unable to find valid certification path" | the S3 server uses a self-signed certificate or one signed by an internal certificate authority that the Java runtime of Gebo.ai does not trust. | Import the CA certificate into a truststore and start Gebo.ai with `-Djavax.net.ssl.trustStore=/certs/truststore.p12 -Djavax.net.ssl.trustStorePassword=...` (see D.4). Never disable certificate checks. |
| TLS error: "No subject alternative names matching ..." | The certificate does not contain the host name typed in Gebo.ai. | Use the host name written in the certificate, or have the certificate reissued with that name. |
| The save of the system is refused although nothing changed | Every save re-tests the connection: the credential expired or was revoked, or the remote system is unreachable now. | Read the message, renew the credential (Part A), update the identity, save again. |
| Publication status *Not processed completely*, error counts above zero | Some contents could not be read (permissions removed, files too big or damaged, remote errors). | Open the tab **Publication log** of the Publishing log window (or the tab **Logs** of the data source) and read the messages; fix the cause and publish again. Contents already indexed are not deleted by a read failure. |
| The chat does not find the contents | The source was saved but not published; the publication is still running; the chat profile does not include the knowledge base; the user is not in the access list. | Check the Publishing log status, the chat profile (Admin > Rag chat profiles) and the Security access settings of the data source (C.5). |

### D.3 Test from the Gebo.ai server

Most connection problems are network problems of the **server**, not of your browser. Run the tests from the machine or container where Gebo.ai runs, so that DNS, proxy and certificates are the same Gebo.ai uses. With the Docker installation:

```
# open a shell in the Gebo.ai container (local Docker installation)
docker exec -it gebo-monolith-gebo.ai-1 sh
# then, inside the container:
curl -sv https://s3.eu-west-1.amazonaws.com/
# if curl is missing in the image, use a curl container on the same Docker network:
docker run --rm --network <gebo-network> curlimages/curl:latest \
  -sv https://s3.eu-west-1.amazonaws.com/
```

- An HTTP status (200, 401, 403, 404...) means that network and TLS work: the problem is the credential, the permissions or the address path.
- No HTTP status ("Could not resolve host", "Connection refused", "timed out", "SSL certificate problem") means DNS, port, firewall, proxy or certificate.
- Use `-k` only to confirm that a problem is the certificate, never as a fix: Gebo.ai always checks certificates.

Use the endpoint of your region, or the **Custom S3 endpoint** (for example `curl -sv https://minio.your-company.com:9000/`). Without credentials S3 answers with an HTTP error such as **403** "Access Denied": that proves that DNS, network, proxy and certificates of the Gebo.ai server are fine, and the problem is the key, the policy or the region (run the tests of A.7). No HTTP answer means DNS, firewall, proxy or certificate. With a self-signed certificate on an S3-compatible server, trust its certificate authority (D.4).

### D.4 Trust an internal certificate authority (Docker)

1. Get the certificate of the authority that signed the server certificate (PEM file, for example `company-ca.pem`).
2. Create a truststore that contains the Java default authorities plus yours:

```
cp "$JAVA_HOME/lib/security/cacerts" truststore.p12
keytool -importcert -noprompt -alias company-ca -file company-ca.pem \
  -keystore truststore.p12 -storepass changeit
```

3. Mount it in the `gebo.ai` service of the Docker Compose file and pass it to the Java runtime:

```
services:
  gebo.ai:
    volumes:
      - ./certs/truststore.p12:/certs/truststore.p12:ro
    environment:
      JAVA_TOOL_OPTIONS: >-
        -Djavax.net.ssl.trustStore=/certs/truststore.p12
        -Djavax.net.ssl.trustStorePassword=changeit
```

4. Recreate only the Gebo.ai container (`docker compose up -d --force-recreate --no-deps gebo.ai`) and test again. If `JAVA_TOOL_OPTIONS` already has values, append these to them.

### D.5 Read the Gebo.ai logs

- Docker: `docker logs --tail 300 gebo-monolith-gebo.ai-1`.
- Installation from the jar: the file `logs/ai.gebo.monolithic.app.log` in the Gebo.ai home folder (`GEBO_HOME`).
- More detail: raise the log level of the `ai.gebo.awss3` package to DEBUG (Spring Boot property `logging.level.ai.gebo.awss3=DEBUG`, for example as the environment variable `LOGGING_LEVEL_AI_GEBO_AWSS3=DEBUG`). Credentials are never written to the logs.
- The tab **Logs** of the data source and the **Publication log** of each publication keep the per-content messages.

## URL references

Every address of AWS used in this guide, written out in full so that it can be opened, copied or checked even on paper. Values between angle brackets (`<your-server>`, `<tenant-id>`...) are your own; the "How to get there" column gives the menu path that reaches the same page when a direct link does not open it.

### Pages of AWS

| Page | Address | How to get there |
| --- | --- | --- |
| AWS Management Console (sign-in) | https://console.aws.amazon.com/ | sign in as an IAM administrator; the account menu at the top right shows the Account ID |
| IAM console (A.2 to A.5) | https://console.aws.amazon.com/iam/ | console search box > **IAM** |
| IAM policies (A.2) | https://console.aws.amazon.com/iam/home#/policies (https://console.aws.amazon.com/iam/home)<br>address of the console: not given in the AWS documentation | IAM console > left pane **Policies** |
| Create policy, JSON policy editor (A.2) | https://console.aws.amazon.com/iam/home#/policies/create (https://console.aws.amazon.com/iam/home)<br>address of the console: not given in the AWS documentation | **Policies** > **Create policy** > **JSON** |
| IAM Policy Simulator (A.3) | https://console.aws.amazon.com/iam/<br>open from the IAM console: AWS says the standalone simulator `https://policysim.aws.amazon.com/` is no longer maintained | IAM console > left pane **Policy simulator** |
| IAM users (A.4, A.5, A.8) | https://console.aws.amazon.com/iam/home#/users (https://console.aws.amazon.com/iam/home)<br>address of the console: not given in the AWS documentation | IAM console > left pane **Users** |
| Create user (A.4) | https://console.aws.amazon.com/iam/home#/users/create (https://console.aws.amazon.com/iam/home)<br>address of the console: not given in the AWS documentation | **Users** > **Create user** |
| Security credentials of a user: access keys (A.5, A.8) | `https://console.aws.amazon.com/iam/home#/users/details/<user-name>?section=security_credentials`<br>address of the console: not given in the AWS documentation | **Users** > the user > tab **Security credentials** > **Access keys** |
| Amazon S3 console (A.6) | https://console.aws.amazon.com/s3/ | console search box > **S3** |
| S3 buckets list with the AWS Region column (A.6) | https://s3.console.aws.amazon.com/s3/buckets<br>address of the console: not given in the AWS documentation | S3 console > left pane **General purpose buckets** |
| Properties of a bucket: Bucket overview, region (A.6) | `https://s3.console.aws.amazon.com/s3/buckets/<bucket>?region=<region>&tab=properties`<br>address of the console: not given in the AWS documentation | buckets list > the bucket > tab **Properties** |
| Permissions of a bucket: bucket policy (D.1) | `https://s3.console.aws.amazon.com/s3/buckets/<bucket>?region=<region>&tab=permissions`<br>address of the console: not given in the AWS documentation | buckets list > the bucket > tab **Permissions** > **Bucket policy** |
| AWS KMS console: key policy of a KMS key (A.2) | https://console.aws.amazon.com/kms/ | console search box > **Key Management Service** > **Customer managed keys** > the key > **Key policy** |
| S3 regional endpoint (Gebo.ai, D.3) | `https://s3.<region>.amazonaws.com` | used by Gebo.ai for the region of the system; outbound HTTPS needed |
| S3 endpoint of the D.3 example (eu-west-1) | https://s3.eu-west-1.amazonaws.com/ | curl test of D.3: without credentials it answers 403 |
| S3 API: list the buckets (Gebo.ai test and tree roots) | `https://s3.<region>.amazonaws.com/` | ListBuckets, `aws s3api list-buckets` (A.7) |
| S3 API: list a folder (Gebo.ai tree and publication) | `https://<bucket>.s3.<region>.amazonaws.com/?list-type=2&delimiter=/&prefix=<prefix>` | ListObjectsV2, `aws s3api list-objects-v2` (A.7) |
| S3 API: read or describe an object (Gebo.ai publication) | `https://<bucket>.s3.<region>.amazonaws.com/<key>` | GetObject and HeadObject, `aws s3 cp` and `aws s3api head-object` (A.7) |
| S3-compatible server endpoint (A.9, B.2) | `https://<server>:<port>` | for example `https://minio.your-company.com:9000` or `http://minio:9000` |
| S3-compatible server, path-style object address | `https://<server>:<port>/<bucket>/<key>` | how Gebo.ai addresses a Custom S3 endpoint (A.9) |
| MinIO Console: access keys (A.9) | `https://<minio-console>` | MinIO Console > **Access Keys** > **Create Access Key** |

### Documentation pages

The vendor documentation this guide is based on, and the source of every vendor picture.

| Document | Address | Used for |
| --- | --- | --- |
| Create IAM policies (console) | https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_create-console.html | the JSON policy editor, separate statements (A.2) |
| IAM JSON policy elements: Resource | https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_resource.html | bucket and object ARNs (A.2) |
| Bucket policy examples using condition keys | https://docs.aws.amazon.com/AmazonS3/latest/userguide/amazon-s3-policy-keys.html | the `s3:prefix` condition (A.2) |
| IAM policy testing with the IAM policy simulator | https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_testing-policies.html | the Policy Simulator (A.3); picture of the Policy Simulator |
| Create an IAM user for workloads that can't use IAM roles | https://docs.aws.amazon.com/IAM/latest/UserGuide/getting-started-workloads.html | the IAM user and its access key (A.4, A.5) |
| Create an IAM user in your AWS account | https://docs.aws.amazon.com/IAM/latest/UserGuide/id_users_create.html | when to use IAM users (Overview) |
| Adding and removing IAM identity permissions | https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_manage-attach-detach.html | attaching the policy to an existing user (A.4) |
| How an IAM administrator can manage IAM user access keys | https://docs.aws.amazon.com/IAM/latest/UserGuide/access-keys-admin-managed.html | creating, deactivating, deleting access keys (A.5, A.8) |
| Update access keys | https://docs.aws.amazon.com/IAM/latest/UserGuide/id-credentials-access-keys-update.html | key rotation (A.8) |
| Manage access keys for IAM users (your own keys) | https://docs.aws.amazon.com/IAM/latest/UserGuide/access-key-self-managed.html | picture of the account menu (A.2) |
| Example 1: Bucket owner granting its users bucket permissions | https://docs.aws.amazon.com/AmazonS3/latest/userguide/example-walkthroughs-managing-access-example1.html | picture of the IAM user and bucket diagram (Overview) |
| Viewing the properties for an S3 general purpose bucket | https://docs.aws.amazon.com/AmazonS3/latest/userguide/view-bucket-properties.html | the bucket Properties tab (A.6) |
| ListBuckets | https://docs.aws.amazon.com/AmazonS3/latest/API/API_ListBuckets.html | `s3:ListAllMyBuckets`, 10,000 buckets limit (A.2, D.1) |
| ListObjectsV2 | https://docs.aws.amazon.com/AmazonS3/latest/API/API_ListObjectsV2.html | `s3:ListBucket`, prefixes as folders (A.2) |
| HeadObject | https://docs.aws.amazon.com/AmazonS3/latest/API/API_HeadObject.html | `s3:GetObject`, 403 instead of 404, SSE-C (A.2, D.1) |
| GetObject | https://docs.aws.amazon.com/AmazonS3/latest/API/API_GetObject.html | `s3:GetObject`, archived objects (A.2, D.1) |
| Amazon S3 error responses | https://docs.aws.amazon.com/AmazonS3/latest/developerguide/ErrorResponses.html | error codes and messages (B.3, D.1) |
| Troubleshoot access denied (403 Forbidden) errors in Amazon S3 | https://docs.aws.amazon.com/AmazonS3/latest/userguide/troubleshoot-403-errors.html | KMS, explicit denies, Requester Pays (A.2, D.1) |
| Cross-Region access with the AWS SDK for Java | https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/s3-cross-region.html | why a bucket must be in the region of the system (A.6) |
| Optimizing Amazon S3 performance | https://docs.aws.amazon.com/AmazonS3/latest/userguide/optimizing-performance.html | request rates and 503 Slow Down (D.1) |
| Configuration and credential file settings (AWS CLI) | https://docs.aws.amazon.com/cli/latest/userguide/cli-configure-files.html | CLI profiles for the tests of A.7 |
| MinIO Console: security and access | https://docs.min.io/enterprise/aistor-object-store/administration/console/security-and-access/ | MinIO access keys (A.9) |
