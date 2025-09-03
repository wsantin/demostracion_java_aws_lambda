const AWS = require('@aws-sdk/client-dynamodb');
const { DynamoDBDocumentClient, PutCommand, QueryCommand } = require('@aws-sdk/lib-dynamodb');
const { v4: uuidv4 } = require('uuid');
const moment = require('moment');

// Configure AWS SDK for LocalStack
const dynamoClient = new AWS.DynamoDBClient({
  region: process.env.REGION || 'us-east-1',
  endpoint: process.env.AWS_ENDPOINT_URL || (process.env.STAGE === 'dev' ? 'http://localhost:4566' : undefined),
  credentials: process.env.STAGE === 'dev' ? {
    accessKeyId: 'test',
    secretAccessKey: 'test'
  } : undefined
});

const docClient = DynamoDBDocumentClient.from(dynamoClient);

/**
 * Process audit events from SQS queue
 * This function receives audit events from the Spring Boot microservice
 * and stores them in DynamoDB for tracking and reporting
 */
exports.processAuditEvents = async (event, context) => {
  console.log('Processing audit events:', JSON.stringify(event, null, 2));
  
  const batchItemFailures = [];
  const tableName = process.env.AUDIT_TABLE_NAME;
  
  try {
    // Process each SQS record
    for (const record of event.Records) {
      try {
        const auditData = JSON.parse(record.body);
        console.log('Processing audit event:', auditData);
        
        // Validate required fields
        if (!auditData.userId || !auditData.action || !auditData.resource) {
          throw new Error('Missing required audit fields: userId, action, resource');
        }
        
        // Create audit record
        const auditRecord = {
          auditId: uuidv4(),
          timestamp: Date.now(),
          userId: auditData.userId,
          action: auditData.action,
          resource: auditData.resource,
          resourceId: auditData.resourceId || null,
          ipAddress: auditData.ipAddress || 'unknown',
          userAgent: auditData.userAgent || 'unknown',
          requestData: auditData.requestData || {},
          responseData: auditData.responseData || {},
          status: auditData.status || 'SUCCESS',
          errorMessage: auditData.errorMessage || null,
          sessionId: auditData.sessionId || null,
          correlationId: auditData.correlationId || uuidv4(),
          environment: process.env.STAGE || 'dev',
          service: 'employee-microservice',
          createdAt: moment().toISOString(),
          ttl: Math.floor(Date.now() / 1000) + (365 * 24 * 60 * 60) // 1 year TTL
        };
        
        // Store in DynamoDB
        const putCommand = new PutCommand({
          TableName: tableName,
          Item: auditRecord
        });
        
        await docClient.send(putCommand);
        console.log('Audit record stored successfully:', auditRecord.auditId);
        
      } catch (error) {
        console.error('Error processing record:', record.messageId, error);
        batchItemFailures.push({
          itemIdentifier: record.messageId
        });
      }
    }
    
    // Return batch processing results
    const response = {
      batchItemFailures
    };
    
    console.log('Batch processing completed. Failures:', batchItemFailures.length);
    return response;
    
  } catch (error) {
    console.error('Critical error in audit processing:', error);
    throw error;
  }
};

/**
 * Get audit logs for a specific user or time range
 */
exports.getAuditLogs = async (userId, startTime, endTime, limit = 100) => {
  const tableName = process.env.AUDIT_TABLE_NAME;
  
  try {
    const queryParams = {
      TableName: tableName,
      IndexName: 'UserIndex',
      KeyConditionExpression: 'userId = :userId',
      ExpressionAttributeValues: {
        ':userId': userId
      },
      ScanIndexForward: false, // Most recent first
      Limit: limit
    };
    
    // Add time range filter if provided
    if (startTime && endTime) {
      queryParams.KeyConditionExpression += ' AND #timestamp BETWEEN :startTime AND :endTime';
      queryParams.ExpressionAttributeNames = { '#timestamp': 'timestamp' };
      queryParams.ExpressionAttributeValues[':startTime'] = startTime;
      queryParams.ExpressionAttributeValues[':endTime'] = endTime;
    }
    
    const queryCommand = new QueryCommand(queryParams);
    const result = await docClient.send(queryCommand);
    
    return {
      success: true,
      data: result.Items || [],
      count: result.Count || 0,
      lastEvaluatedKey: result.LastEvaluatedKey
    };
    
  } catch (error) {
    console.error('Error querying audit logs:', error);
    return {
      success: false,
      error: error.message,
      data: [],
      count: 0
    };
  }
};