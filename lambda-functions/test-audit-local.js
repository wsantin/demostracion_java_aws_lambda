const { processAuditEvents } = require('./src/handlers/auditHandler');

// Mock SQS event for testing
const mockSQSEvent = {
  Records: [
    {
      messageId: "test-message-1",
      body: JSON.stringify({
        userId: "admin",
        action: "CREATE_EMPLOYEE",
        resource: "employee",
        resourceId: "emp-001",
        ipAddress: "192.168.1.100",
        userAgent: "PostmanRuntime/7.26.8",
        requestData: {
          firstName: "Juan",
          lastName: "Perez",
          email: "juan.perez@company.com",
          department: "IT"
        },
        status: "SUCCESS"
      }),
      receiptHandle: "test-receipt-handle-1"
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
  awsRequestId: 'test-request-id'
};

async function testAuditHandler() {
  console.log('🧪 Testing Audit Handler locally...');
  console.log('📋 Mock SQS Event:', JSON.stringify(mockSQSEvent, null, 2));
  
  try {
    console.log('\n⚡ Invoking processAuditEvents function...');
    const result = await processAuditEvents(mockSQSEvent, mockContext);
    
    console.log('\n✅ Function executed successfully!');
    console.log('📊 Result:', JSON.stringify(result, null, 2));
    
    if (result.batchItemFailures && result.batchItemFailures.length === 0) {
      console.log('\n🎉 SUCCESS: All messages processed without failures!');
    } else {
      console.log('\n⚠️  WARNING: Some messages failed to process:', result.batchItemFailures);
    }
    
  } catch (error) {
    console.error('\n❌ ERROR: Function execution failed:', error);
    process.exit(1);
  }
}

// Run the test
testAuditHandler().then(() => {
  console.log('\n🏁 Test completed successfully!');
  process.exit(0);
}).catch((error) => {
  console.error('\n💥 Test failed:', error);
  process.exit(1);
});