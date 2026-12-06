import { useCallback, useState } from 'react'
import { createCar, deleteCar, fetchCar, fetchCars, updateCar } from '../../api/cars.js'
import Field from '../../components/Field.jsx'
import Loading from '../../components/Loading.jsx'
import Notice from '../../components/Notice.jsx'
import { TableSkeleton } from '../../components/Skeleton.jsx'
import StatusBadge from '../../components/StatusBadge.jsx'
import { formatPrice } from '../../utils/format.js'
import { BODY_TYPES, CAR_STATUSES, FUEL_TYPES, TRANSMISSIONS } from '../../utils/labels.js'
import { useForm } from '../../utils/useForm.js'
import { usePagedList } from '../../utils/usePagedList.js'
import { required } from '../../utils/validators.js'

const EMPTY = {
  brand: '', model: '', year: '', bodyType: '', fuelType: '', transmission: '',
  engine: '', mileage: '', color: '', price: '', description: '', photoUrls: '',
}

const MAX_YEAR = new Date().getFullYear()

const RULES = {
  brand: required('Вкажіть марку'),
  model: required('Вкажіть модель'),
  // The server also refuses years after next year (CarServiceImpl.apply).
  year: (v) => (Number(v) >= 1950 && Number(v) <= MAX_YEAR ? '' : `Рік випуску: від 1950 до ${MAX_YEAR}`),
  bodyType: required('Вкажіть тип кузова'),
  fuelType: required('Вкажіть тип пального'),
  transmission: required('Вкажіть коробку передач'),
  mileage: (v) => (v !== '' && Number(v) >= 0 ? '' : 'Вкажіть пробіг (0 або більше)'),
  price: (v) => (Number(v) > 0 ? '' : 'Ціна має бути більшою за нуль'),
  photoUrls: (v) =>
    v.split('\n').map((line) => line.trim()).filter(Boolean).every((url) => /^https?:\/\/\S+$/.test(url))
      ? ''
      : 'Кожне посилання має починатися з http:// або https://',
}

function toForm(car) {
  return {
    ...EMPTY,
    ...Object.fromEntries(Object.keys(EMPTY).map((key) => [key, car[key] ?? ''])),
    photoUrls: (car.photoUrls || []).join('\n'),
  }
}

function toRequest(values) {
  return {
    brand: values.brand.trim(),
    model: values.model.trim(),
    year: Number(values.year),
    bodyType: values.bodyType,
    fuelType: values.fuelType,
    transmission: values.transmission,
    engine: values.engine.trim() || null,
    mileage: Number(values.mileage),
    color: values.color.trim() || null,
    price: Number(values.price),
    description: values.description.trim() || null,
    photoUrls: values.photoUrls.split('\n').map((line) => line.trim()).filter(Boolean),
  }
}

function Select({ form, name, label, options }) {
  return (
    <Field label={label} error={form.errorOf(name)}>
      <select {...form.bind(name)}>
        <option value="">Оберіть…</option>
        {Object.entries(options).map(([value, text]) => (
          <option key={value} value={value}>{text}</option>
        ))}
      </select>
    </Field>
  )
}

/** Add / edit form (FR-7). {@code car} is null when adding. */
function CarForm({ car, onSaved, onCancel }) {
  const form = useForm(car ? toForm(car) : EMPTY, RULES)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  const handleSubmit = async (event) => {
    event.preventDefault()
    form.touchAll()
    if (!form.valid) return
    setBusy(true)
    setError('')
    try {
      const body = toRequest(form.values)
      await (car ? updateCar(car.id, body) : createCar(body))
      onSaved(car ? 'Зміни збережено' : 'Автомобіль додано')
    } catch (err) {
      form.setServerErrors(Object.fromEntries(
        Object.entries(err.fieldErrors).map(([key, value]) => [key.replace(/\[\d+]$/, ''), value]),
      ))
      setError(err.message)
      setBusy(false)
    }
  }

  return (
    <form className="card form" onSubmit={handleSubmit} noValidate>
      <h2>{car ? `Редагування: ${car.brand} ${car.model}` : 'Новий автомобіль'}</h2>
      <Notice>{error}</Notice>
      <div className="form-grid">
        <Field label="Марка" error={form.errorOf('brand')}><input {...form.bind('brand')} /></Field>
        <Field label="Модель" error={form.errorOf('model')}><input {...form.bind('model')} /></Field>
        <Field label="Рік випуску" error={form.errorOf('year')}><input type="number" {...form.bind('year')} /></Field>
        <Select form={form} name="bodyType" label="Тип кузова" options={BODY_TYPES} />
        <Select form={form} name="fuelType" label="Пальне" options={FUEL_TYPES} />
        <Select form={form} name="transmission" label="Коробка передач" options={TRANSMISSIONS} />
        <Field label="Двигун" error={form.errorOf('engine')}><input {...form.bind('engine')} /></Field>
        <Field label="Пробіг, км" error={form.errorOf('mileage')}><input type="number" min="0" {...form.bind('mileage')} /></Field>
        <Field label="Колір" error={form.errorOf('color')}><input {...form.bind('color')} /></Field>
        <Field label="Ціна, $" error={form.errorOf('price')}><input type="number" min="0" step="0.01" {...form.bind('price')} /></Field>
      </div>
      <Field label="Опис і комплектація" error={form.errorOf('description')}>
        <textarea rows={4} {...form.bind('description')} />
      </Field>
      <Field label="Фото (посилання, по одному в рядку)" error={form.errorOf('photoUrls')}>
        <textarea rows={3} {...form.bind('photoUrls')} />
      </Field>
      <div className="actions">
        <button type="submit" className="btn btn--primary" disabled={busy}>Зберегти</button>
        <button type="button" className="btn" onClick={onCancel}>Скасувати</button>
      </div>
    </form>
  )
}

/** Catalogue management (FR-7): table with add, edit and delete. */
export default function AdminCarsPage() {
  const list = usePagedList(useCallback((page) => fetchCars({ sort: 'NEWEST', page, size: 20 }), []))
  const [editing, setEditing] = useState(undefined) // undefined = form closed, null = new car, object = edit
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')
  const [opening, setOpening] = useState(false)

  const openForm = async (summary) => {
    setMessage('')
    setError('')
    if (!summary) return setEditing(null)
    setOpening(true)
    try {
      setEditing(await fetchCar(summary.id)) // full details: the list item has no description or photos
    } catch (err) {
      setError(err.message)
    } finally {
      setOpening(false)
    }
  }

  const handleSaved = (text) => {
    setEditing(undefined)
    setMessage(text)
    list.reload()
  }

  const handleDelete = async (car) => {
    if (!window.confirm(`Видалити ${car.brand} ${car.model}?`)) return
    setMessage('')
    setError('')
    try {
      await deleteCar(car.id)
      setMessage('Автомобіль видалено')
      list.reload()
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <main className="admin-page">
      <header className="admin-head">
        <h1 className="admin-head__title">Керування каталогом</h1>
      </header>
      <Notice type="success">{message}</Notice>
      <Notice>{error || list.error}</Notice>
      {editing !== undefined ? (
        <CarForm key={editing?.id ?? 'new'} car={editing} onSaved={handleSaved} onCancel={() => setEditing(undefined)} />
      ) : (
        <div className="toolbar">
          <button type="button" className="btn btn--primary" onClick={() => openForm(null)}>
            Додати автомобіль
          </button>
        </div>
      )}
      {list.loading && list.items.length === 0 && <TableSkeleton rows={8} cols={6} />}
      {((list.loading && list.items.length > 0) || opening) && <Loading lines={2} />}
      {list.items.length > 0 && (
        <div className="table-wrap">
          <table className="table">
            <thead>
              <tr><th>№</th><th>Автомобіль</th><th>Рік</th><th>Ціна</th><th>Статус</th><th>Дії</th></tr>
            </thead>
            <tbody>
              {list.items.map((car) => (
                <tr key={car.id}>
                  <td data-label="№" className="num">{car.id}</td>
                  <td data-label="Автомобіль">{car.brand} {car.model}</td>
                  <td data-label="Рік">{car.year}</td>
                  <td data-label="Ціна">{formatPrice(car.price)}</td>
                  <td data-label="Статус"><StatusBadge status={car.status} labels={CAR_STATUSES} /></td>
                  <td data-label="Дії">
                    <div className="actions">
                      <button type="button" className="btn btn--small" onClick={() => openForm(car)}>Редагувати</button>
                      <button type="button" className="btn btn--small btn--danger" onClick={() => handleDelete(car)}>Видалити</button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      {!list.loading && !list.last && (
        <button type="button" className="btn list-more" onClick={list.loadMore}>Показати ще</button>
      )}
    </main>
  )
}
