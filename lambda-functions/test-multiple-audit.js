const { processAuditEvents } = require('./src/handlers/auditHandler');

// Mock multiple SQS events for batch testing
const mockBatchSQSEvent = {
  Records: [
    {
      messageId: "test-update-1",
      body: JSON.stringify({
        userId: "admin",
        action: "UPDATE_EMPLOYEE",
        resource: "employee",
        resourceId: "emp-001",
        ipAddress: "192.168.1.100",
        userAgent: "PostmanRuntime/7.26.8",
        requestData: {
          salary: 75000,
          department: "HR"
        },
        status: "SUCCESS"
      }),
      receiptHandle: "test-receipt-handle-update"
    },
    {
      messageId: "test-delete-1",
      body: JSON.stringify({
        userId: "admin",
        action: "DELETE_EMPLOYEE",
        resource: "employee",
        resourceId: "emp-001",
        ipAddress: "192.168.1.100",
        userAgent: "PostmanRuntime/7.26.8",
        status: "SUCCESS"
      }),
      receiptHandle: "test-receipt-handle-delete"
    },
    {
      messageId: "test-get-1",
      body: JSON.stringify({
        userId: "user123",
        action: "GET_EMPLOYEE",
        resource: "employee",
        resourceId: "emp-001",
        ipAddress: "192.168.1.101",
        userAgent: "Mozilla/5.0",
        status: "SUCCESS"
      }),
      receiptHandle: "test-receipt-handle-get"
    },
    {
      messageId: "test-list-1",
      body: JSON.stringify({
        userId: "user123",
        action: "LIST_EMPLOYEES",
        resource: "employee",
        ipAddress: "192.168.1.101",
        userAgent: "Mozilla/5.0",
        requestData: {
          page: 0,
          size: 10
        },
        status: "SUCCESS"
      }),
      receiptHandle: "test-receipt-handle-list"
    }
  ]
};

// Set environment variables for LocalStack
process.env.AWS_ACCESS_KEY_ID = 'test';
process.env.AWS_SECRET_ACCESS_KEY = 'test';
process.env.AWS_DEFAULT_REGION = 'us-east-1';
process.env.AWS_ENDPOINT_URL = 'http://localhost:4566';
process.env.STAGE = 'dev';
process.env.REGION = 'us-east-1';
process.env.AUDIT_TABLE_NAME = 'rrhh-employee_audit_logs_dev';

// Mock context
const mockContext = {
  functionName: 'auditHandler',
  functionVersion: '1.0',
  awsRequestId: 'test-batch-request-id'
};

async function testBatchAuditHandler() {
  console.log('🧪 Testing Batch Audit Handler locally...');
  console.log(`📦 Processing ${mockBatchSQSEvent.Records.length} messages in batch`);
  
  try {
    console.log('\n⚡ Invoking processAuditEvents function for batch...');
    const result = await processAuditEvents(mockBatchSQSEvent, mockContext);
    
    console.log('\n✅ Batch function executed successfully!');
    console.log('📊 Result:', JSON.stringify(result, null, 2));
    
    if (result.batchItemFailures && result.batchItemFailures.length === 0) {
      console.log(`\n🎉 SUCCESS: All ${mockBatchSQSEvent.Records.length} messages processed without failures!`);
    } else {
      console.log('\n⚠️  WARNING: Some messages failed to process:', result.batchItemFailures);
    }
    
  } catch (error) {
    console.error('\n❌ ERROR: Batch function execution failed:', error);
    process.exit(1);
  }
}

// Run the test
testBatchAuditHandler().then(() => {
  console.log('\n🏁 Batch test completed successfully!');
  process.exit(0);
}).catch((error) => {
  console.error('\n💥 Batch test failed:', error);
  process.exit(1);
});