// Smoke test against the three Spring Boot services. Requires Node 22+.
// Every run creates synthetic records. It never prints PINs or full card identifiers.
import assert from 'node:assert/strict'
import { randomUUID } from 'node:crypto'

const base = 'http://127.0.0.1:8081/api'
let cookie = ''
async function request(path, data, expected, headers = {}) {
  const res = await fetch(base + path, {
    method: data ? 'POST' : 'GET',
    headers: {'Content-Type': 'application/json', Cookie:cookie, ...headers},
    body: data ? JSON.stringify(data) : undefined
  })
  const next = res.headers.get('set-cookie')
  if (next && !('Cookie' in headers)) cookie = next.split(';')[0]
  assert.equal(res.status, expected, path + ' returned HTTP ' + res.status)
  return res.json()
}

const mkForm = (annualSalaryUsd, existingCardCount) => ({
  fullName:'Test Applicant', email:'test@example.com', employmentType:'SALARIED',
  annualSalaryUsd, existingCardCount, documentType:'PASSPORT',
  documentNumber:'DEMO-' + randomUUID().slice(0,12).toUpperCase()
})
async function apply(form) {
  const receipt = await request('/applications',form,202)
  const result = await request('/applications/'+receipt.applicationId, null,200)
  return {result,credentials:receipt.demoCredentials}
}
for (const [salary,count,score,limit] of [
  [49999,0,50,null], [50000,0,150,10000], [200000,1,150,10000],
  [200000.01,1,500,40000], [250000,2,300,20000]
]) {
  const form = mkForm(salary,count)
  const {result,credentials} = await apply(form)
  assert.equal(result.score,score)
  assert.equal(result.limitUsd,limit)
  if (score === 50) {
    assert.equal(result.status,'DOCUMENTS_REQUIRED')
    assert.equal(credentials,null)
    assert.equal(result.cardId,null)
  } else assert.equal(result.status,'APPROVED')
  if (score !== 500) continue
  const again = await apply({...form,annualSalaryUsd:1000})
  assert.ok(again.result.reusedScore)
  assert.equal(again.result.score,500)
  const cardPath = '/cards/'+result.cardId
  const hdr = {'X-Card-Id':result.cardId}
  const pin = {
    cardNumber:credentials.cardNumber, documentNumber:form.documentNumber,
    firstTimePin:credentials.firstTimePin, newPin:'0123', confirmPin:'0123'
  }
  await request(cardPath,null,404,{Cookie:''})
  await request('/pin/setup',{...pin,documentNumber:'DEMO-WRONG'},400,hdr)
  await request('/pin/setup',{...pin,firstTimePin:'0000'},400,hdr)
  await request('/pin/setup',{...pin,confirmPin:'3210'},400,hdr)
  await request('/pin/setup',pin,200,hdr)
  await request('/pin/setup',pin,409,hdr)
  const view = await request(cardPath,null,200)
  assert.ok(view.pinSetupComplete)
  assert.ok(!('firstTimePin' in view))
}
await request('/applications',mkForm(-1,0),400)
console.log('PASS: scores, boundaries, saved score, ownership, masked card, PIN checks and validation.')
