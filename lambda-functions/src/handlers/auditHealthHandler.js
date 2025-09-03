const AWS = require('@aws-sdk/client-dynamodb');
const { DynamoDBDocumentClient, ScanCommand } = require('@aws-sdk/lib-dynamodb');
const { SQSClient, GetQueueAttributesCommand } = require('@aws-sdk/client-sqs');

// Configure AWS SDK for LocalStack
const dynamoClient = new AWS.DynamoDBClient({
  region: process.env.REGION || 'us-east-1',
  endpoint: process.env.AWS_ENDPOINT_URL || (process.env.STAGE === 'dev' ? 'http://localhost:4566' : undefined),
  credentials: process.env.STAGE === 'dev' ? {
    accessKeyId: 'test',
    secretAccessKey: 'test'
  } : undefined
});

const sqsClient = new SQSClient({
  region: process.env.REGION || 'us-east-1',
  endpoint: process.env.AWS_ENDPOINT_URL || (process.env.STAGE === 'dev' ? 'http://localhost:4566' : undefined),
  credentials: process.env.STAGE === 'dev' ? {
    accessKeyId: 'test',
    secretAccessKey: 'test'
  } : undefined
});

const docClient = DynamoDBDocumentClient.from(dynamoClient);

/**
 * Health check for audit system
 * Checks DynamoDB table, SQS queue, and system status
 */
exports.checkHealth = async (event, context) => {
  console.log('Performing health check for audit system');
  
  const tableName = process.env.AUDIT_TABLE_NAME;
  const queueUrl = process.env.AUDIT_QUEUE_URL;
  
  const healthChecks = {
    timestamp: new Date().toISOString(),
    service: 'audit-system',
    version: '2.0.0',
    environment: process.env.STAGE || 'dev',
    status: 'healthy',
    checks: {}
  };
  
  try {
    // Check DynamoDB table
    healthChecks.checks.dynamodb = await checkDynamoDB(tableName);
    
    // Check SQS queue
    healthChecks.checks.sqs = await checkSQSQueue(queueUrl);
    
    // Check overall system status
    const allHealthy = Object.values(healthChecks.checks).every(check => check.status === 'healthy');
    healthChecks.status = allHealthy ? 'healthy' : 'degraded';
    
    // Add system info
    healthChecks.systemInfo = {
      nodeVersion: process.version,
      platform: process.platform,
      memoryUsage: process.memoryUsage(),
      uptime: process.uptime()
    };
    
    console.log('Health check completed:', healthChecks.status);
    
    return {
      statusCode: healthChecks.status === 'healthy' ? 200 : 503,
      headers: {
        'Content-Type': 'application/json',
        'Access-Control-Allow-Origin': '*',
        'Access-Control-Allow-Headers': 'Content-Type',
        'Access-Control-Allow-Methods': 'GET, OPTIONS'
      },
      body: JSON.stringify(healthChecks, null, 2)
    };
    
  } catch (error) {
    console.error('Health check failed:', error);
    
    healthChecks.status = 'unhealthy';
    healthChecks.error = error.message;
    
    return {
      statusCode: 500,
      headers: {
        'Content-Type': 'application/json',
        'Access-Control-Allow-Origin': '*'
      },
      body: JSON.stringify(healthChecks, null, 2)
    };
  }
};

/**
 * Check DynamoDB table health
 */
async function checkDynamoDB(tableName) {
  const check = {
    service: 'DynamoDB',
    status: 'healthy',
    details: {}
  };
  
  try {
    const startTime = Date.now();
    
    // Try to scan table with limit 1
    const scanCommand = new ScanCommand({
      TableName: tableName,
      Limit: 1,
      Select: 'COUNT'
    });
    
    const result = await docClient.send(scanCommand);
    const responseTime = Date.now() - startTime;
    
    check.details = {
      tableName: tableName,
      responseTime: `${responseTime}ms`,
      itemCount: result.Count || 0,
      lastChecked: new Date().toISOString()
    };
    
    if (responseTime > 5000) {
      check.status = 'degraded';
      check.warning = 'High response time detected';
    }
    
  } catch (error) {
    check.status = 'unhealthy';
    check.error = error.message;
    check.details.errorCode = error.name;
  }
  
  return check;
}

/**
 * Check SQS queue health
 */
async function checkSQSQueue(queueUrl) {
  const check = {
    service: 'SQS',
    status: 'healthy',
    details: {}
  };
  
  try {
    const startTime = Date.now();
    
    // Get queue attributes
    const getAttributesCommand = new GetQueueAttributesCommand({
      QueueUrl: queueUrl,
      AttributeNames: [
        'ApproximateNumberOfMessages',
        'ApproximateNumberOfMessagesNotVisible',
        'ApproximateNumberOfMessagesDelayed'
      ]
    });
    
    const result = await sqsClient.send(getAttributesCommand);
    const responseTime = Date.now() - startTime;
    
    const attributes = result.Attributes || {};
    const messagesInQueue = parseInt(attributes.ApproximateNumberOfMessages || '0');
    const messagesInFlight = parseInt(attributes.ApproximateNumberOfMessagesNotVisible || '0');
    
    check.details = {
      queueUrl: queueUrl,
      responseTime: `${responseTime}ms`,
      messagesInQueue,
      messagesInFlight,
      messagesDelayed: parseInt(attributes.ApproximateNumberOfMessagesDelayed || '0'),
      lastChecked: new Date().toISOString()
    };
    
    // Check for potential issues
    if (messagesInQueue > 100) {
      check.status = 'degraded';
      check.warning = `High number of messages in queue: ${messagesInQueue}`;
    }
    
    if (responseTime > 3000) {
      check.status = 'degraded';
      check.warning = 'High SQS response time detected';
    }
    
  } catch (error) {
    check.status = 'unhealthy';
    check.error = error.message;
    check.details.errorCode = error.name;
  }
  
  return check;
}