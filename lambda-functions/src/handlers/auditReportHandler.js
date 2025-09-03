const AWS = require('@aws-sdk/client-dynamodb');
const { DynamoDBDocumentClient, ScanCommand, QueryCommand } = require('@aws-sdk/lib-dynamodb');
const { S3Client, PutObjectCommand } = require('@aws-sdk/client-s3');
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

const s3Client = new S3Client({
  region: process.env.REGION || 'us-east-1',
  endpoint: process.env.AWS_ENDPOINT_URL || (process.env.STAGE === 'dev' ? 'http://localhost:4566' : undefined),
  credentials: process.env.STAGE === 'dev' ? {
    accessKeyId: 'test',
    secretAccessKey: 'test'
  } : undefined,
  forcePathStyle: true // Required for LocalStack
});

const docClient = DynamoDBDocumentClient.from(dynamoClient);

/**
 * Generate audit report (HTTP endpoint and scheduled task)
 */
exports.generateAuditReport = async (event, context) => {
  console.log('Generating audit report. Event:', JSON.stringify(event, null, 2));
  
  const tableName = process.env.AUDIT_TABLE_NAME;
  const bucketName = process.env.AUDIT_BUCKET_NAME;
  
  try {
    // Parse parameters from HTTP request or use defaults for scheduled execution
    let startDate, endDate, userId;
    
    if (event.httpMethod) {
      // HTTP API Gateway request
      const queryParams = event.queryStringParameters || {};
      startDate = queryParams.startDate || moment().subtract(7, 'days').format('YYYY-MM-DD');
      endDate = queryParams.endDate || moment().format('YYYY-MM-DD');
      userId = queryParams.userId;
    } else {
      // Scheduled execution - daily report
      startDate = moment().subtract(1, 'days').format('YYYY-MM-DD');
      endDate = moment().format('YYYY-MM-DD');
    }
    
    console.log(`Generating report from ${startDate} to ${endDate} for user: ${userId || 'all'}`);
    
    // Query audit data
    const auditData = await getAuditData(tableName, startDate, endDate, userId);
    
    // Generate report
    const report = generateReportData(auditData, startDate, endDate);
    
    // Store report in S3
    const reportKey = `audit-reports/${moment().format('YYYY/MM/DD')}/audit-report-${Date.now()}.json`;
    
    await s3Client.send(new PutObjectCommand({
      Bucket: bucketName,
      Key: reportKey,
      Body: JSON.stringify(report, null, 2),
      ContentType: 'application/json',
      Metadata: {
        generatedAt: new Date().toISOString(),
        reportType: 'audit-summary',
        period: `${startDate}_to_${endDate}`,
        userId: userId || 'all'
      }
    }));
    
    console.log('Report stored successfully:', reportKey);
    
    // Return response
    const response = {
      success: true,
      message: 'Audit report generated successfully',
      data: {
        reportKey,
        period: `${startDate} to ${endDate}`,
        totalEvents: report.summary.totalEvents,
        uniqueUsers: report.summary.uniqueUsers,
        topActions: report.summary.topActions.slice(0, 5)
      },
      timestamp: new Date().toISOString()
    };
    
    if (event.httpMethod) {
      // HTTP response
      return {
        statusCode: 200,
        headers: {
          'Content-Type': 'application/json',
          'Access-Control-Allow-Origin': '*',
          'Access-Control-Allow-Headers': 'Content-Type',
          'Access-Control-Allow-Methods': 'GET, POST, OPTIONS'
        },
        body: JSON.stringify(response)
      };
    } else {
      // Scheduled execution response
      return response;
    }
    
  } catch (error) {
    console.error('Error generating audit report:', error);
    
    const errorResponse = {
      success: false,
      message: 'Error generating audit report',
      error: error.message,
      timestamp: new Date().toISOString()
    };
    
    if (event.httpMethod) {
      return {
        statusCode: 500,
        headers: {
          'Content-Type': 'application/json',
          'Access-Control-Allow-Origin': '*'
        },
        body: JSON.stringify(errorResponse)
      };
    } else {
      throw error;
    }
  }
};

/**
 * Get audit data from DynamoDB
 */
async function getAuditData(tableName, startDate, endDate, userId) {
  const startTimestamp = moment(startDate).startOf('day').valueOf();
  const endTimestamp = moment(endDate).endOf('day').valueOf();
  
  try {
    let params;
    
    if (userId) {
      // Query by user
      params = {
        TableName: tableName,
        IndexName: 'UserIndex',
        KeyConditionExpression: 'userId = :userId AND #timestamp BETWEEN :startTime AND :endTime',
        ExpressionAttributeNames: {
          '#timestamp': 'timestamp'
        },
        ExpressionAttributeValues: {
          ':userId': userId,
          ':startTime': startTimestamp,
          ':endTime': endTimestamp
        }
      };
      
      const queryCommand = new QueryCommand(params);
      const result = await docClient.send(queryCommand);
      return result.Items || [];
      
    } else {
      // Scan all data within time range
      params = {
        TableName: tableName,
        FilterExpression: '#timestamp BETWEEN :startTime AND :endTime',
        ExpressionAttributeNames: {
          '#timestamp': 'timestamp'
        },
        ExpressionAttributeValues: {
          ':startTime': startTimestamp,
          ':endTime': endTimestamp
        }
      };
      
      const items = [];
      let lastEvaluatedKey;
      
      do {
        if (lastEvaluatedKey) {
          params.ExclusiveStartKey = lastEvaluatedKey;
        }
        
        const scanCommand = new ScanCommand(params);
        const result = await docClient.send(scanCommand);
        
        if (result.Items) {
          items.push(...result.Items);
        }
        
        lastEvaluatedKey = result.LastEvaluatedKey;
        
      } while (lastEvaluatedKey);
      
      return items;
    }
    
  } catch (error) {
    console.error('Error querying audit data:', error);
    return [];
  }
}

/**
 * Generate report data structure
 */
function generateReportData(auditData, startDate, endDate) {
  const summary = {
    totalEvents: auditData.length,
    uniqueUsers: new Set(auditData.map(item => item.userId)).size,
    period: `${startDate} to ${endDate}`,
    generatedAt: new Date().toISOString()
  };
  
  // Count actions
  const actionCounts = {};
  const userCounts = {};
  const resourceCounts = {};
  const statusCounts = {};
  const hourlyActivity = {};
  
  auditData.forEach(item => {
    // Actions
    actionCounts[item.action] = (actionCounts[item.action] || 0) + 1;
    
    // Users
    userCounts[item.userId] = (userCounts[item.userId] || 0) + 1;
    
    // Resources
    resourceCounts[item.resource] = (resourceCounts[item.resource] || 0) + 1;
    
    // Status
    statusCounts[item.status] = (statusCounts[item.status] || 0) + 1;
    
    // Hourly activity
    const hour = moment(item.timestamp).format('YYYY-MM-DD HH:00');
    hourlyActivity[hour] = (hourlyActivity[hour] || 0) + 1;
  });
  
  // Sort and format
  summary.topActions = Object.entries(actionCounts)
    .sort(([,a], [,b]) => b - a)
    .map(([action, count]) => ({ action, count }));
    
  summary.topUsers = Object.entries(userCounts)
    .sort(([,a], [,b]) => b - a)
    .slice(0, 10)
    .map(([userId, count]) => ({ userId, count }));
    
  summary.resourceBreakdown = Object.entries(resourceCounts)
    .map(([resource, count]) => ({ resource, count }));
    
  summary.statusBreakdown = Object.entries(statusCounts)
    .map(([status, count]) => ({ status, count }));
  
  return {
    summary,
    details: {
      events: auditData.map(item => ({
        auditId: item.auditId,
        timestamp: moment(item.timestamp).toISOString(),
        userId: item.userId,
        action: item.action,
        resource: item.resource,
        resourceId: item.resourceId,
        status: item.status,
        ipAddress: item.ipAddress
      }))
    },
    analytics: {
      hourlyActivity: Object.entries(hourlyActivity)
        .sort(([a], [b]) => a.localeCompare(b))
        .map(([hour, count]) => ({ hour, count }))
    }
  };
}