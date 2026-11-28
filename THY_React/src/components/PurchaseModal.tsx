import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import Button from './Button';
import type { Territorio } from '../data/territorios';
import type { TransaccionAdmin } from '../data/adminData';
import type { OrdenApiRequest } from '../services/ordenService';
import { validarEmail, validarTelefono } from '../utils/validaciones';
import { useAuth } from '../context/AuthContext';

export interface PurchaseModalProps {
  isOpen: boolean;
  onClose: () => void;
  onSubmitOrder?: (payload: OrdenApiRequest) => Promise<TransaccionAdmin>;
  territorio: Territorio;
}

export const PurchaseModal: React.FC<PurchaseModalProps> = ({
  isOpen,
  onClose,
  onSubmitOrder,
  territorio
}) => {
  const { session, isAuthenticated } = useAuth();
  const [isSuccess, setIsSuccess] = useState(false);
  const [createdOrder, setCreatedOrder] = useState<TransaccionAdmin | null>(null);
  const [formData, setFormData] = useState({
    nombre: session?.nombre || '',
    email: session?.correo || '',
    telefono: '',
    cantidad: 1,
    metodoPago: ''
  });
  const [errors, setErrors] = useState<Record<string, string>>({});
  const [serverError, setServerError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  if (!isOpen) return null;

  const handleClose = () => {
    setIsSuccess(false);
    setCreatedOrder(null);
    setServerError(null);
    setFormData({
      nombre: session?.nombre || '',
      email: session?.correo || '',
      telefono: '',
      cantidad: 1,
      metodoPago: ''
    });
    setErrors({});
    onClose();
  };

  const handleInputChange = (
    e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>
  ) => {
    const { name, value } = e.target;
    setFormData((prev) => ({
      ...prev,
      [name]: name === 'cantidad' ? Math.max(1, parseInt(value, 10) || 1) : value
    }));
    if (errors[name]) {
      setErrors((prev) => {
        const next = { ...prev };
        delete next[name];
        return next;
      });
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setServerError(null);
    const newErrors: Record<string, string> = {};

    const nombreVal = formData.nombre.trim() || session?.nombre || '';
    const emailVal = formData.email.trim() || session?.correo || '';

    if (!nombreVal) {
      newErrors.nombre = 'El nombre completo es obligatorio.';
    }

    if (!emailVal) {
      newErrors.email = 'El correo electrónico es obligatorio.';
    } else if (!validarEmail(emailVal)) {
      newErrors.email = 'Ingrese un correo electrónico válido.';
    }

    if (!formData.telefono.trim()) {
      newErrors.telefono = 'El número de teléfono es obligatorio.';
    } else if (!validarTelefono(formData.telefono)) {
      newErrors.telefono =
        'Ingrese un teléfono de contacto válido (ej: +56 9 1234 5678).';
    }

    if (!formData.metodoPago) {
      newErrors.metodoPago = 'Debe seleccionar un método de pago.';
    }

    if (Object.keys(newErrors).length > 0) {
      setErrors(newErrors);
      return;
    }

    setSubmitting(true);
    try {
      if (onSubmitOrder) {
        const order = await onSubmitOrder({
          items: [{ productoId: territorio.id, cantidad: formData.cantidad }],
          compradorNombre: nombreVal,
          compradorEmail: emailVal,
          compradorTelefono: formData.telefono.trim(),
          metodoPago: formData.metodoPago
        });
        setCreatedOrder(order);
      }
      setErrors({});
      setIsSuccess(true);
    } catch (err) {
      setServerError(
        err instanceof Error
          ? err.message
          : 'No se pudo procesar la orden de compra.'
      );
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div
      className="modal d-block"
      tabIndex={-1}
      style={{ backgroundColor: 'rgba(0,0,0,0.6)' }}
      onClick={handleClose}
    >
      <div
        className="modal-dialog modal-dialog-centered"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="modal-content custom-modal">
          {/* Cabecera del Modal con Resumen del Territorio */}
          <div className="modal-header custom-modal-header d-flex justify-content-between align-items-center">
            <div>
              <h5 className="modal-title fw-bold mb-1">
                Solicitud de Adquisición
              </h5>
              <div className="d-flex align-items-center gap-2">
                <span className="badge bg-success">{territorio.nombre}</span>
                <span
                  className="fw-semibold text-success"
                  style={{ fontSize: '0.9rem' }}
                >
                  {territorio.precio} USD
                </span>
              </div>
            </div>
            <button
              type="button"
              className="btn-close"
              aria-label="Cerrar"
              onClick={handleClose}
            ></button>
          </div>

          {!isAuthenticated ? (
            <div className="modal-body p-4 text-center">
              <div className="mb-3" style={{ fontSize: '2.5rem' }}>
                🔐
              </div>
              <h5 className="fw-bold mb-2">Inicia sesión para comprar</h5>
              <p className="text-muted small mb-4">
                Para generar una orden de compra asociada a tu cuenta y emitir tu
                comprobante, debes autenticarte primero.
              </p>
              <div className="d-flex justify-content-center gap-2">
                <Link
                  to="/iniciar-sesion"
                  className="btn btn-success btn-sm px-3"
                  onClick={handleClose}
                >
                  Iniciar Sesión
                </Link>
                <Link
                  to="/registrar"
                  className="btn btn-outline-success btn-sm px-3"
                  onClick={handleClose}
                >
                  Crear Cuenta
                </Link>
              </div>
            </div>
          ) : isSuccess ? (
            /* Vista de confirmación / Éxito */
            <div className="modal-body p-4 text-center">
              <div className="py-2">
                <div className="mb-3" style={{ fontSize: '2.8rem' }}>
                  🎉
                </div>
                <h4
                  className="fw-bold mb-3"
                  style={{ color: 'var(--color-primary)' }}
                >
                  ¡Orden registrada correctamente!
                </h4>
                {createdOrder && (
                  <p className="mb-2">
                    Código de orden:{' '}
                    <span className="badge bg-success">{createdOrder.id}</span>
                  </p>
                )}
                <p
                  className="text-secondary mb-4"
                  style={{ fontSize: '0.95rem', lineHeight: '1.6' }}
                >
                  Un ejecutivo fiduciario te contactará a la brevedad para
                  coordinar la transacción.
                </p>
                <div
                  className="p-3 rounded-3 border text-start mb-4"
                  style={{
                    backgroundColor: 'var(--color-bg)',
                    borderColor: 'var(--color-border)'
                  }}
                >
                  <div className="small text-muted mb-1">
                    Resumen de la orden:
                  </div>
                  <div
                    className="fw-semibold"
                    style={{ color: 'var(--color-text)' }}
                  >
                    {formData.nombre || session?.nombre}
                  </div>
                  <div className="text-muted small">
                    {formData.email || session?.correo} • {formData.telefono}
                  </div>
                  <div className="text-muted small mt-1">
                    Método de pago: <strong>{formData.metodoPago}</strong>
                  </div>
                  {createdOrder && (
                    <div className="text-success fw-bold small mt-1">
                      Total: {createdOrder.monto} ({createdOrder.estado})
                    </div>
                  )}
                </div>
                <div className="d-flex justify-content-center gap-2">
                  <Link
                    to="/mis-ordenes"
                    className="btn btn-outline-success px-3 py-2"
                    onClick={handleClose}
                  >
                    Ver Mis Órdenes
                  </Link>
                  <Button
                    variant="success"
                    className="px-4 py-2"
                    onClick={handleClose}
                  >
                    Cerrar
                  </Button>
                </div>
              </div>
            </div>
          ) : (
            /* Formulario interactivo */
            <form onSubmit={handleSubmit} noValidate>
              <div className="modal-body p-4">
                <p className="text-muted small mb-3">
                  Completa los siguientes datos para iniciar el protocolo
                  fiduciario de adquisición territorial.
                </p>

                {serverError && (
                  <div className="alert alert-danger py-2 small mb-3" role="alert">
                    ⚠️ {serverError}
                  </div>
                )}

                {/* Nombre completo */}
                <div className="mb-3">
                  <label
                    htmlFor="modalNombre"
                    className="form-label form-label-custom"
                  >
                    Nombre Completo *
                  </label>
                  <input
                    type="text"
                    id="modalNombre"
                    name="nombre"
                    className={`form-control form-control-custom ${
                      errors.nombre ? 'is-invalid border-danger' : ''
                    }`}
                    placeholder="Ej: Sofía Valenzuela"
                    value={formData.nombre || session?.nombre || ''}
                    onChange={handleInputChange}
                  />
                  {errors.nombre && (
                    <div className="twy-error-msg">{errors.nombre}</div>
                  )}
                </div>

                {/* Correo electrónico */}
                <div className="mb-3">
                  <label
                    htmlFor="modalEmail"
                    className="form-label form-label-custom"
                  >
                    Correo Electrónico *
                  </label>
                  <input
                    type="email"
                    id="modalEmail"
                    name="email"
                    className={`form-control form-control-custom ${
                      errors.email ? 'is-invalid border-danger' : ''
                    }`}
                    placeholder="ejemplo@twy.com"
                    value={formData.email || session?.correo || ''}
                    onChange={handleInputChange}
                  />
                  {errors.email && (
                    <div className="twy-error-msg">{errors.email}</div>
                  )}
                </div>

                <div className="row g-3 mb-3">
                  {/* Teléfono */}
                  <div className="col-md-8">
                    <label
                      htmlFor="modalTelefono"
                      className="form-label form-label-custom"
                    >
                      Número de Teléfono *
                    </label>
                    <input
                      type="tel"
                      id="modalTelefono"
                      name="telefono"
                      className={`form-control form-control-custom ${
                        errors.telefono ? 'is-invalid border-danger' : ''
                      }`}
                      placeholder="+56 9 1234 5678"
                      value={formData.telefono}
                      onChange={handleInputChange}
                    />
                    {errors.telefono && (
                      <div className="twy-error-msg">{errors.telefono}</div>
                    )}
                  </div>

                  {/* Cantidad */}
                  <div className="col-md-4">
                    <label
                      htmlFor="modalCantidad"
                      className="form-label form-label-custom"
                    >
                      Cantidad *
                    </label>
                    <input
                      type="number"
                      id="modalCantidad"
                      name="cantidad"
                      min={1}
                      max={territorio.stock ?? 10}
                      className="form-control form-control-custom"
                      value={formData.cantidad}
                      onChange={handleInputChange}
                    />
                  </div>
                </div>

                {/* Método de pago */}
                <div className="mb-3">
                  <label
                    htmlFor="modalMetodoPago"
                    className="form-label form-label-custom"
                  >
                    Método de Pago *
                  </label>
                  <select
                    id="modalMetodoPago"
                    name="metodoPago"
                    className={`form-select form-select-custom ${
                      errors.metodoPago ? 'is-invalid border-danger' : ''
                    }`}
                    value={formData.metodoPago}
                    onChange={handleInputChange}
                  >
                    <option value="">Seleccione un método de pago...</option>
                    <option value="Transferencia Bancaria Internacional (SWIFT)">
                      Transferencia Bancaria Internacional (SWIFT)
                    </option>
                    <option value="Criptoactivo / Bitcoin (BTC)">
                      Criptoactivo / Bitcoin (BTC)
                    </option>
                    <option value="Fondo Fiduciario / Escrow">
                      Fondo Fiduciario / Escrow
                    </option>
                    <option value="Tarjeta Corporativa">
                      Tarjeta Corporativa
                    </option>
                  </select>
                  {errors.metodoPago && (
                    <div className="twy-error-msg">{errors.metodoPago}</div>
                  )}
                </div>
              </div>

              <div className="modal-footer custom-modal-footer">
                <Button variant="cancel" size="sm" onClick={handleClose}>
                  Cancelar
                </Button>
                <Button
                  type="submit"
                  variant="success"
                  size="sm"
                  className="px-3"
                  disabled={submitting}
                >
                  {submitting ? 'Procesando...' : 'Confirmar Solicitud'}
                </Button>
              </div>
            </form>
          )}
        </div>
      </div>
    </div>
  );
};

export default PurchaseModal;
