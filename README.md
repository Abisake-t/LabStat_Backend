# BrokerXpress Backend

## Required Cloud Infrastructure

 - AWS SNS
   - Standard (not FIFO)
   - Topic (**name must start with AmazonTextract)
 - AWS SQS
   - Standard (not FIFO)
   - Defaults for the rest
   - Queue
     - Subscribed to the above Topic
 - AWS DynamoDB
   - Single table
     - transactionId
     - jobId
     - sortId
   - OnDemand
   - Global Secondary Index
     - Must match value in application

## Deployment

This services is created as a Jib-based Maven project. Building the image and using it in any standard containerized product should just be:

```shell
# With Maven
mvn compile jib:dockerBuild -Dimage=514329541303.dkr.ecr.us-east-1.amazonaws.com/sandf-backend:latest

# With Skaffold
skaffold build --push=false --tag=latest --default-repo=514329541303.dkr.ecr.us-east-1.amazonaws.com
```
