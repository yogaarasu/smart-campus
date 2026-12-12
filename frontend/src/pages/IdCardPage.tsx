import { PageHeader } from '../components/ui'
import { PdfPreview } from '../components/PdfPreview'

export default function IdCardPage() {
  return (
    <>
      <PageHeader title="Digital ID card" hint="A temporary card in the college template. If your photo or signature is missing, ask your class tutor to upload it, then reopen this page." />
      <div className="max-w-xl"><PdfPreview url="/id-cards/student/me/pdf" filename="id-card.pdf" /></div>
    </>
  )
}
